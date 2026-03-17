package com.praveen.logistics.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateRouteRequest {

    @NotBlank(message = "Route name is required")
    private String routeName;

    @NotBlank(message = "Start location is required")
    private String startLocation;

    @NotBlank(message = "End location is required")
    private String endLocation;

    @NotNull(message = "Distance is required")
    @Positive(message = "Distance must be positive")
    private Double distance;

    @NotNull(message = "Estimated time is required")
    @Positive(message = "Estimated time must be positive")
    private Integer estimatedTime;
}