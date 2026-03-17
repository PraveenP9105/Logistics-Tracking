package com.praveen.logistics.service;

import com.praveen.logistics.dto.CreateShipmentRequest;
import com.praveen.logistics.dto.TrackingResponse;
import com.praveen.logistics.entity.*;
import com.praveen.logistics.exception.BadRequestException;
import com.praveen.logistics.exception.ResourceNotFoundException;
import com.praveen.logistics.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final RouteRepository routeRepository;
    private final TrackingLogRepository trackingLogRepository;
    private final NotificationService notificationService;

    public Shipment createShipment(CreateShipmentRequest request) {

        Route route = routeRepository.findById(request.getRouteId())
                .orElseThrow(() -> new ResourceNotFoundException("Route not found"));

        Shipment shipment = Shipment.builder()
                .trackingNumber(generateTrackingNumber())
                .senderName(request.getSenderName())
                .receiverName(request.getReceiverName())
                .origin(request.getOrigin())
                .destination(request.getDestination())
                .currentStatus(ShipmentStatus.CREATED)
                .route(route)
                .build();

        Shipment savedShipment = shipmentRepository.save(shipment);

        // Create initial tracking log
        TrackingLog log = TrackingLog.builder()
                .shipment(savedShipment)
                .status(ShipmentStatus.CREATED)
                .timestamp(LocalDateTime.now())
                .build();

        trackingLogRepository.save(log);

        return savedShipment;
    }

    private String generateTrackingNumber() {
        return "TRK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public Shipment updateShipmentStatus(Long shipmentId, ShipmentStatus newStatus) {

        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found"));

        // Business Rule: Cannot update if already delivered
        if (shipment.getCurrentStatus() == ShipmentStatus.DELIVERED) {
            throw new BadRequestException("Delivered shipment cannot be updated");
        }

        shipment.setCurrentStatus(newStatus);
        Shipment updatedShipment = shipmentRepository.save(shipment);

        notificationService.sendStatusNotification(updatedShipment);

        // Create tracking log automatically
        TrackingLog log = TrackingLog.builder()
                .shipment(updatedShipment)
                .status(newStatus)
                .timestamp(java.time.LocalDateTime.now())
                .latitude(updatedShipment.getCurrentLatitude())
                .longitude(updatedShipment.getCurrentLongitude())
                .build();

        trackingLogRepository.save(log);

        return updatedShipment;
    }

    public Shipment updateShipmentLocation(Long shipmentId,
            Double latitude,
            Double longitude) {

        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found"));

        // Rule: Cannot update location if delivered
        if (shipment.getCurrentStatus() == ShipmentStatus.DELIVERED) {
            throw new BadRequestException("Cannot update location of delivered shipment");
        }

        shipment.setCurrentLatitude(latitude);
        shipment.setCurrentLongitude(longitude);

        Shipment updatedShipment = shipmentRepository.save(shipment);

        // Check if destination reached (simple distance logic)
        if (isDestinationReached(updatedShipment)) {
            updatedShipment.setCurrentStatus(ShipmentStatus.DELIVERED);
            shipmentRepository.save(updatedShipment);

            notificationService.sendStatusNotification(updatedShipment);
        }

        // Create tracking log
        TrackingLog log = TrackingLog.builder()
                .shipment(updatedShipment)
                .status(updatedShipment.getCurrentStatus())
                .latitude(latitude)
                .longitude(longitude)
                .timestamp(java.time.LocalDateTime.now())
                .build();

        trackingLogRepository.save(log);

        return updatedShipment;
    }

    private boolean isDestinationReached(Shipment shipment) {

        if (shipment.getDestinationLatitude() == null ||
                shipment.getDestinationLongitude() == null) {
            return false;
        }

        double latDiff = Math.abs(shipment.getCurrentLatitude() - shipment.getDestinationLatitude());
        double lonDiff = Math.abs(shipment.getCurrentLongitude() - shipment.getDestinationLongitude());

        // Simple threshold (approx ~100 meters logic)
        return latDiff < 0.001 && lonDiff < 0.001;
    }

    public TrackingResponse getShipmentByTrackingNumber(String trackingNumber) {

        Shipment shipment = shipmentRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Shipment not found"));

        List<TrackingLog> logs = trackingLogRepository.findByShipmentId(shipment.getId());

        List<TrackingResponse.TrackingHistory> historyList = logs.stream()
                .map(log -> TrackingResponse.TrackingHistory.builder()
                        .status(log.getStatus())
                        .latitude(log.getLatitude())
                        .longitude(log.getLongitude())
                        .timestamp(log.getTimestamp())
                        .build())
                .toList();

        return TrackingResponse.builder()
                .trackingNumber(shipment.getTrackingNumber())
                .currentStatus(shipment.getCurrentStatus())
                .currentLatitude(shipment.getCurrentLatitude())
                .currentLongitude(shipment.getCurrentLongitude())
                .origin(shipment.getOrigin())
                .destination(shipment.getDestination())
                .history(historyList)
                .build();
    }
}