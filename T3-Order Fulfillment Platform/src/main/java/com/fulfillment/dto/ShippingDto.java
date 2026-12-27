package com.fulfillment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShippingDto {
    @NotNull(message = "Order ID is required")
    private Long orderId;

    private Long packingId;

    @NotBlank(message = "Carrier is required")
    private String carrier;

    private BigDecimal shippingCost;
    private LocalDate estimatedDelivery;
}
