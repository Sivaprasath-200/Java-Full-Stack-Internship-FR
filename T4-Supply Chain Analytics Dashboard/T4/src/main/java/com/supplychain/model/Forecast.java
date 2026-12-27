package com.supplychain.model;

import com.supplychain.util.ForecastConfidence;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "forecasts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Forecast {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Inventory product;

    @NotBlank(message = "Forecast period is required")
    @Column(name = "forecast_period", nullable = false, length = 60)
    private String forecastPeriod;

    @Column(name = "predicted_demand", nullable = false)
    private Integer predictedDemand = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "confidence_score", nullable = false, length = 20)
    private ForecastConfidence confidenceScore = ForecastConfidence.MEDIUM;

    @Column(name = "actual_demand")
    private Integer actualDemand;

    @Transient
    public BigDecimal getAccuracyPercentage() {
        if (actualDemand == null || predictedDemand == null || predictedDemand == 0) {
            return BigDecimal.ZERO;
        }
        int diff = Math.abs(actualDemand - predictedDemand);
        double ratio = Math.max(0.0, 1.0 - ((double) diff / Math.max(actualDemand, predictedDemand)));
        return BigDecimal.valueOf(ratio * 100.0).setScale(1, RoundingMode.HALF_UP);
    }
}
