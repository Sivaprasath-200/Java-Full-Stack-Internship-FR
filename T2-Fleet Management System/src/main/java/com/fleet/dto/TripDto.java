package com.fleet.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class TripDto {
    private Long id;

    @NotNull(message = "Vehicle is required")
    private Long vehicleId;

    @NotNull(message = "Driver is required")
    private Long driverId;

    @NotNull(message = "Route is required")
    private Long routeId;

    @NotNull(message = "Trip date is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate tripDate;

    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime startTime;

    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime endTime;

    private Double distanceTraveled = 0.0;

    private String status = "PLANNED";
}
