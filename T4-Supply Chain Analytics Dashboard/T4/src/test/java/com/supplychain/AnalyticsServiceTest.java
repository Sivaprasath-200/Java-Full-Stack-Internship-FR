package com.supplychain;

import com.supplychain.dto.DashboardDto;
import com.supplychain.model.CostAnalytics;
import com.supplychain.repository.CostAnalyticsRepository;
import com.supplychain.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock private KpiService kpiService;
    @Mock private InventoryService inventoryService;
    @Mock private SupplierService supplierService;
    @Mock private OrderService orderService;
    @Mock private ForecastService forecastService;
    @Mock private CostAnalyticsRepository costAnalyticsRepository;

    @InjectMocks
    private AnalyticsService analyticsService;

    @Test
    void testGetDashboardSummary() {
        when(kpiService.findByName("On-Time Delivery")).thenReturn(Optional.empty());
        when(kpiService.findByName("Order Cycle Time")).thenReturn(Optional.empty());
        when(supplierService.findAllPerformances()).thenReturn(List.of());
        when(inventoryService.getTotalInventoryValue()).thenReturn(BigDecimal.valueOf(50000));
        when(orderService.countOrdersInTransit()).thenReturn(3L);
        when(supplierService.countActiveSuppliers()).thenReturn(4L);
        when(inventoryService.findLowStockItems()).thenReturn(List.of());
        when(forecastService.getAverageForecastAccuracy()).thenReturn(BigDecimal.valueOf(87.3));
        when(costAnalyticsRepository.findAll()).thenReturn(List.of(
                new CostAnalytics(1L, "Freight", BigDecimal.valueOf(12000), "Dec 2024", "Shipping")
        ));

        DashboardDto dto = analyticsService.getDashboardSummary();
        assertNotNull(dto);
        assertEquals(BigDecimal.valueOf(50000), dto.getTotalInventoryValue());
        assertEquals(3L, dto.getOrdersInTransit());
    }
}
