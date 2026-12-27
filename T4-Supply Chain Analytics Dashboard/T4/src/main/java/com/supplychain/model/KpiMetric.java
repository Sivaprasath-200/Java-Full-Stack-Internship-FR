package com.supplychain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "kpi_metrics")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class KpiMetric {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "KPI name is required")
    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal value = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal target = BigDecimal.ZERO;

    @NotBlank(message = "Category is required")
    @Column(nullable = false, length = 80)
    private String category;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    @Transient
    public String getStatusLabel() {
        if (value == null || target == null || target.compareTo(BigDecimal.ZERO) == 0) {
            return "Near Target";
        }
        double val = value.doubleValue();
        double tgt = target.doubleValue();
        if (val > tgt * 1.03) {
            return "Exceeds";
        } else if (val >= tgt) {
            return "Above Target";
        } else if (val >= tgt * 0.95) {
            return "Near Target";
        }
        return "Below Target";
    }
}
