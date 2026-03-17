package com.praveen.logistics.service;

import com.praveen.logistics.entity.Notification;
import com.praveen.logistics.entity.Shipment;
import com.praveen.logistics.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public void sendStatusNotification(Shipment shipment) {

        String message = "Shipment " + shipment.getTrackingNumber() +
                " is now " + shipment.getCurrentStatus();

        // Simulate sending SMS/Email
        System.out.println("Sending Notification: " + message);

        Notification notification = Notification.builder()
                .shipment(shipment)
                .message(message)
                .sentAt(LocalDateTime.now())
                .deliveryStatus("SENT")
                .build();

        notificationRepository.save(notification);
    }
}