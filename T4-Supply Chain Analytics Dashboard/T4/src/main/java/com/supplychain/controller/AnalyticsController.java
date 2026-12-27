package com.supplychain.controller;

import com.supplychain.service.AnalyticsService;
import com.supplychain.service.ReportService;
import com.supplychain.service.SupplierService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.IOException;

@Controller
@RequestMapping("/reports")
@RequiredArgsConstructor
public class AnalyticsController {

    private final ReportService reportService;
    private final AnalyticsService analyticsService;
    private final SupplierService supplierService;

    @GetMapping
    public String listReports(Model model) {
        model.addAttribute("costs", analyticsService.findAllCosts());
        model.addAttribute("risks", supplierService.findAllRisks());
        return "reports/list";
    }

    @GetMapping("/generate")
    public String generatePage() {
        return "reports/generate";
    }

    @GetMapping("/download/kpi")
    public ResponseEntity<byte[]> downloadKpiReport() throws IOException {
        return buildExcelResponse(reportService.generateKpiReport(), "kpi-metrics-report.xlsx");
    }

    @GetMapping("/download/suppliers")
    public ResponseEntity<byte[]> downloadSupplierReport() throws IOException {
        return buildExcelResponse(reportService.generateSupplierPerformanceReport(), "supplier-performance-report.xlsx");
    }

    @GetMapping("/download/forecasts")
    public ResponseEntity<byte[]> downloadForecastReport() throws IOException {
        return buildExcelResponse(reportService.generateForecastReport(), "demand-forecasts-report.xlsx");
    }

    @GetMapping("/download/inventory")
    public ResponseEntity<byte[]> downloadInventoryReport() throws IOException {
        return buildExcelResponse(reportService.generateInventoryReport(), "inventory-report.xlsx");
    }

    private ResponseEntity<byte[]> buildExcelResponse(byte[] bytes, String filename) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(bytes);
    }
}
