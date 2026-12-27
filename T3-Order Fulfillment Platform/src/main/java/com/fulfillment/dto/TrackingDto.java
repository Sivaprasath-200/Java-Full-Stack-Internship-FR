package com.fulfillment.dto;

import com.fulfillment.util.TrackingStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrackingDto {
    @NotNull(message = "Shipment ID is required")
    private Long shipmentId;

    @NotNull(message = "Status is required")
    private TrackingStatus status;

    @NotBlank(message = "Location is required")
    private String location;

    private BigDecimal latitude;
    private BigDecimal longitude;
    private String description;
}
