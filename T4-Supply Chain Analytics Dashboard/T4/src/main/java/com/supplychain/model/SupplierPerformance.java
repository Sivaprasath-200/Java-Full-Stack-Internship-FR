package com.supplychain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "supplier_performance")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SupplierPerformance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @Column(name = "on_time_delivery", nullable = false, precision = 5, scale = 2)
    private BigDecimal onTimeDelivery = BigDecimal.ZERO;

    @Column(name = "quality_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal qualityScore = BigDecimal.ZERO;

    @Column(name = "cost_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal costScore = BigDecimal.ZERO;

    @Column(name = "communication_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal communicationScore = BigDecimal.ZERO;

    @Column(name = "overall_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal overallScore = BigDecimal.ZERO;

    @PrePersist
    @PreUpdate
    public void calculateOverallScore() {
        if (onTimeDelivery != null && qualityScore != null && costScore != null && communicationScore != null) {
            this.overallScore = onTimeDelivery
                    .add(qualityScore)
                    .add(costScore)
                    .add(communicationScore)
                    .divide(BigDecimal.valueOf(4), 2, RoundingMode.HALF_UP);
        }
    }

    @Transient
    public String getPerformanceTier() {
        if (overallScore == null) {
            return "Needs Improvement";
        }
        double score = overallScore.doubleValue();
        if (score >= 95.0) {
            return "Top Performer";
        } else if (score >= 90.0) {
            return "Exceeds Target";
        } else if (score >= 80.0) {
            return "Meeting Target";
        }
        return "Needs Improvement";
    }
}
