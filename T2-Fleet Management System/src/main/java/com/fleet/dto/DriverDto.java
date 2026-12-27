package com.fleet.dto;

import com.fleet.util.DriverStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DriverDto {
    private Long id;

    @NotNull(message = "User account is required")
    private Long userId;

    @NotBlank(message = "License number is required")
    private String licenseNumber;

    @NotNull(message = "Experience years is required")
    @Min(value = 0, message = "Experience cannot be negative")
    private Integer experienceYears = 0;

    @NotBlank(message = "Vehicle type qualification is required")
    private String vehicleType;

    private DriverStatus status = DriverStatus.AVAILABLE;

    private String phone;
}
