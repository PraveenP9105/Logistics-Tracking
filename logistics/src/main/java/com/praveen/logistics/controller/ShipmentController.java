package com.praveen.logistics.controller;

import com.praveen.logistics.dto.CreateShipmentRequest;
import com.praveen.logistics.dto.TrackingResponse;
import com.praveen.logistics.dto.UpdateShipmentLocationRequest;
import com.praveen.logistics.dto.UpdateShipmentStatusRequest;
import com.praveen.logistics.entity.Shipment;
import com.praveen.logistics.service.ShipmentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/shipments")
@RequiredArgsConstructor
public class ShipmentController {

    private final ShipmentService shipmentService;

    @PostMapping
    public Shipment createShipment(@Valid @RequestBody CreateShipmentRequest request) {
        return shipmentService.createShipment(request);
    }

    @PutMapping("/{id}/status")
    public Shipment updateStatus(@PathVariable Long id,
            @Valid @RequestBody UpdateShipmentStatusRequest request) {

        return shipmentService.updateShipmentStatus(id, request.getStatus());
    }

    @PutMapping("/{id}/location")
    public Shipment updateLocation(@PathVariable Long id,
            @Valid @RequestBody UpdateShipmentLocationRequest request) {

        return shipmentService.updateShipmentLocation(
                id,
                request.getLatitude(),
                request.getLongitude());
    }

    @GetMapping("/track/{trackingNumber}")
    public TrackingResponse trackShipment(@PathVariable String trackingNumber) {
        return shipmentService.getShipmentByTrackingNumber(trackingNumber);
    }
}