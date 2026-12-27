package com.supplychain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardDto {
    private BigDecimal onTimeDeliveryRate;
    private BigDecimal totalInventoryValue;
    private BigDecimal avgOrderCycleTime;
    private BigDecimal avgSupplierQuality;
    private long ordersInTransit;
    private long activeSuppliers;
    private long lowStockCount;
    private BigDecimal forecastAccuracy;
    private Map<String, BigDecimal> costByCategory;
    private List<String> deliveryTrendLabels;
    private List<BigDecimal> deliveryTrendValues;
}
