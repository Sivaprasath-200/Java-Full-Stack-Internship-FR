package com.fulfillment.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WarehouseDto {
    private Long id;

    @NotBlank(message = "Zone is required")
    private String zone;

    @NotBlank(message = "Aisle is required")
    private String aisle;

    @NotBlank(message = "Shelf is required")
    private String shelf;

    @NotBlank(message = "Bin is required")
    private String bin;

    private String productSku;

    @Min(value = 0, message = "Quantity cannot be negative")
    private Integer quantity;

    @Min(value = 1, message = "Max capacity must be at least 1")
    private Integer maxCapacity;
}
