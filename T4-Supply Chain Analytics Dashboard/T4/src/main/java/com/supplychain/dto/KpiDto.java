package com.supplychain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class KpiDto {
    private Long id;
    private String name;
    private BigDecimal value;
    private BigDecimal target;
    private String category;
    private String statusLabel;
    private LocalDateTime updatedAt;
}
