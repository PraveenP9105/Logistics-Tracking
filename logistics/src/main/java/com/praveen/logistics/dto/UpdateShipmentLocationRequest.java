package com.praveen.logistics.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

@Data
public class UpdateShipmentLocationRequest {
    @NotNull(message = "Latitude is required")
    private Double latitude;

    @NotNull(message = "Longitude is required")
    private Double longitude;
}