package com.praveen.logistics.dto;

import com.praveen.logistics.entity.ShipmentStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class TrackingResponse {

    private String trackingNumber;
    private ShipmentStatus currentStatus;
    private Double currentLatitude;
    private Double currentLongitude;
    private String origin;
    private String destination;

    private List<TrackingHistory> history;

    @Data
    @Builder
    public static class TrackingHistory {
        private ShipmentStatus status;
        private Double latitude;
        private Double longitude;
        private LocalDateTime timestamp;
    }
}