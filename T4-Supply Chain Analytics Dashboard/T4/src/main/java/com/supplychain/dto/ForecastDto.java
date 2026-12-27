package com.supplychain.dto;

import com.supplychain.util.ForecastConfidence;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ForecastDto {
    private Long id;
    private Long productId;
    private String productName;
    private String sku;
    private String forecastPeriod;
    private Integer predictedDemand;
    private ForecastConfidence confidenceScore;
    private Integer actualDemand;
    private BigDecimal accuracyPercentage;
}
