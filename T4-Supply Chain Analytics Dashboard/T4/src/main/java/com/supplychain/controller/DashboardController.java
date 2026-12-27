package com.supplychain.controller;

import com.supplychain.config.AppConfig;
import com.supplychain.dto.DashboardDto;
import com.supplychain.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final AnalyticsService analyticsService;
    private final KpiService kpiService;
    private final ForecastService forecastService;
    private final SupplierService supplierService;
    private final InventoryService inventoryService;
    private final AppConfig appConfig;

    @GetMapping
    public String index(Model model) {
        DashboardDto summary = analyticsService.getDashboardSummary();
        model.addAttribute("summary", summary);
        model.addAttribute("kpis", kpiService.getAllKpiDtos());
        model.addAttribute("suppliers", supplierService.findAllPerformances());
        model.addAttribute("forecasts", forecastService.getAllForecastDtos());
        model.addAttribute("currency", appConfig.getCurrency());
        return "dashboard/index";
    }

    @GetMapping("/kpi")
    public String kpiDashboard(Model model) {
        model.addAttribute("kpis", kpiService.getAllKpiDtos());
        model.addAttribute("summary", analyticsService.getDashboardSummary());
        return "dashboard/kpi";
    }

    @GetMapping("/forecasts")
    public String forecastsDashboard(Model model) {
        model.addAttribute("forecasts", forecastService.getAllForecastDtos());
        model.addAttribute("avgAccuracy", forecastService.getAverageForecastAccuracy());
        return "dashboard/forecasts";
    }

    @GetMapping("/suppliers")
    public String suppliersDashboard(Model model) {
        model.addAttribute("suppliers", supplierService.getSupplierSummaries());
        model.addAttribute("performances", supplierService.findAllPerformances());
        return "dashboard/suppliers";
    }

    @GetMapping("/inventory")
    public String inventoryDashboard(Model model) {
        model.addAttribute("items", inventoryService.findAll());
        model.addAttribute("lowStockItems", inventoryService.findLowStockItems());
        model.addAttribute("totalValue", inventoryService.getTotalInventoryValue());
        model.addAttribute("categoryValues", inventoryService.getInventoryValueByCategory());
        model.addAttribute("currency", appConfig.getCurrency());
        return "dashboard/inventory";
    }
}
