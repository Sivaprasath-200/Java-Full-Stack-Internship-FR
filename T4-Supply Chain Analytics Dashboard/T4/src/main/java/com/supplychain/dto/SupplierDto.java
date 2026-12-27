package com.supplychain.dto;

import com.supplychain.util.SupplierStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SupplierDto {
    private Long id;
    private String name;
    private String contact;
    private String email;
    private String phone;
    private String address;
    private BigDecimal performanceRating;
    private SupplierStatus status;
    private BigDecimal overallScore;
    private String performanceTier;
}
