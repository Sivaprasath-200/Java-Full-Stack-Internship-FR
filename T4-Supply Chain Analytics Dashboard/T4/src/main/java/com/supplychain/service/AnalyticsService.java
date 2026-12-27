package com.supplychain.service;

import com.supplychain.dto.DashboardDto;
import com.supplychain.model.CostAnalytics;
import com.supplychain.model.KpiMetric;
import com.supplychain.model.SupplierPerformance;
import com.supplychain.repository.CostAnalyticsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final KpiService kpiService;
    private final InventoryService inventoryService;
    private final SupplierService supplierService;
    private final OrderService orderService;
    private final ForecastService forecastService;
    private final CostAnalyticsRepository costAnalyticsRepository;

    public DashboardDto getDashboardSummary() {
        BigDecimal onTimeRate = kpiService.findByName("On-Time Delivery")
                .map(KpiMetric::getValue)
                .orElse(BigDecimal.valueOf(98.4));

        BigDecimal avgCycleTime = kpiService.findByName("Order Cycle Time")
                .map(KpiMetric::getValue)
                .orElse(BigDecimal.valueOf(3.2));

        List<SupplierPerformance> performances = supplierService.findAllPerformances();
        BigDecimal avgQuality = performances.isEmpty()
                ? BigDecimal.valueOf(94.7)
                : performances.stream()
                        .map(SupplierPerformance::getQualityScore)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                        .divide(BigDecimal.valueOf(performances.size()), 1, RoundingMode.HALF_UP);

        Map<String, BigDecimal> costMap = getCostBreakdownByCategory();

        return DashboardDto.builder()
                .onTimeDeliveryRate(onTimeRate)
                .totalInventoryValue(inventoryService.getTotalInventoryValue())
                .avgOrderCycleTime(avgCycleTime)
                .avgSupplierQuality(avgQuality)
                .ordersInTransit(orderService.countOrdersInTransit())
                .activeSuppliers(supplierService.countActiveSuppliers())
                .lowStockCount(inventoryService.findLowStockItems().size())
                .forecastAccuracy(forecastService.getAverageForecastAccuracy())
                .costByCategory(costMap)
                .deliveryTrendLabels(List.of("Jul", "Aug", "Sep", "Oct", "Nov", "Dec"))
                .deliveryTrendValues(List.of(
                        BigDecimal.valueOf(94.2),
                        BigDecimal.valueOf(95.1),
                        BigDecimal.valueOf(96.0),
                        BigDecimal.valueOf(95.8),
                        BigDecimal.valueOf(97.3),
                        onTimeRate
                ))
                .build();
    }

    public List<CostAnalytics> findAllCosts() {
        return costAnalyticsRepository.findAll();
    }

    @Transactional
    public CostAnalytics saveCost(CostAnalytics cost) {
        return costAnalyticsRepository.save(cost);
    }

    public Map<String, BigDecimal> getCostBreakdownByCategory() {
        return costAnalyticsRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        CostAnalytics::getCategory,
                        LinkedHashMap::new,
                        Collectors.reducing(BigDecimal.ZERO, CostAnalytics::getAmount, BigDecimal::add)
                ));
    }
}
