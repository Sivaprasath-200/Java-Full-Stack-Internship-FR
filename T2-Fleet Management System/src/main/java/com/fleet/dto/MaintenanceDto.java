package com.fleet.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

@Data
public class MaintenanceDto {
    private Long id;

    @NotNull(message = "Vehicle is required")
    private Long vehicleId;

    @NotBlank(message = "Maintenance type is required")
    private String maintenanceType;

    private String description;

    @NotNull(message = "Scheduled date is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate scheduledDate;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate completedDate;

    @Min(value = 0, message = "Cost cannot be negative")
    private Double cost = 0.0;

    private String status = "SCHEDULED";
}
