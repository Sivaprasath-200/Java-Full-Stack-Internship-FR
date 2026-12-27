package com.supplychain.service;

import com.supplychain.dto.ForecastDto;
import com.supplychain.dto.KpiDto;
import com.supplychain.model.Inventory;
import com.supplychain.model.SupplierPerformance;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final KpiService kpiService;
    private final SupplierService supplierService;
    private final ForecastService forecastService;
    private final InventoryService inventoryService;

    public byte[] generateKpiReport() throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("KPI Metrics");
            createHeaderRow(workbook, sheet, new String[]{"ID", "KPI Name", "Current Value", "Target", "Category", "Status", "Updated At"});

            List<KpiDto> kpis = kpiService.getAllKpiDtos();
            int rowIdx = 1;
            for (KpiDto kpi : kpis) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(kpi.getId() != null ? kpi.getId() : 0);
                row.createCell(1).setCellValue(kpi.getName());
                row.createCell(2).setCellValue(kpi.getValue() != null ? kpi.getValue().doubleValue() : 0.0);
                row.createCell(3).setCellValue(kpi.getTarget() != null ? kpi.getTarget().doubleValue() : 0.0);
                row.createCell(4).setCellValue(kpi.getCategory());
                row.createCell(5).setCellValue(kpi.getStatusLabel());
                row.createCell(6).setCellValue(kpi.getUpdatedAt() != null ? kpi.getUpdatedAt().toString() : "");
            }
            autoSizeColumns(sheet, 7);
            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] generateSupplierPerformanceReport() throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Supplier Performance");
            createHeaderRow(workbook, sheet, new String[]{"Supplier", "On-Time Delivery %", "Quality Score", "Cost Score", "Communication Score", "Overall Score", "Tier"});

            List<SupplierPerformance> list = supplierService.findAllPerformances();
            int rowIdx = 1;
            for (SupplierPerformance sp : list) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(sp.getSupplier() != null ? sp.getSupplier().getName() : "N/A");
                row.createCell(1).setCellValue(sp.getOnTimeDelivery().doubleValue());
                row.createCell(2).setCellValue(sp.getQualityScore().doubleValue());
                row.createCell(3).setCellValue(sp.getCostScore().doubleValue());
                row.createCell(4).setCellValue(sp.getCommunicationScore().doubleValue());
                row.createCell(5).setCellValue(sp.getOverallScore().doubleValue());
                row.createCell(6).setCellValue(sp.getPerformanceTier());
            }
            autoSizeColumns(sheet, 7);
            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] generateForecastReport() throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Demand Forecasts");
            createHeaderRow(workbook, sheet, new String[]{"Product", "SKU", "Period", "Predicted Demand", "Actual Demand", "Confidence", "Accuracy %"});

            List<ForecastDto> list = forecastService.getAllForecastDtos();
            int rowIdx = 1;
            for (ForecastDto f : list) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(f.getProductName());
                row.createCell(1).setCellValue(f.getSku());
                row.createCell(2).setCellValue(f.getForecastPeriod());
                row.createCell(3).setCellValue(f.getPredictedDemand() != null ? f.getPredictedDemand() : 0);
                row.createCell(4).setCellValue(f.getActualDemand() != null ? f.getActualDemand() : 0);
                row.createCell(5).setCellValue(f.getConfidenceScore() != null ? f.getConfidenceScore().getLabel() : "");
                row.createCell(6).setCellValue(f.getAccuracyPercentage() != null ? f.getAccuracyPercentage().doubleValue() : 0.0);
            }
            autoSizeColumns(sheet, 7);
            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] generateInventoryReport() throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Inventory");
            createHeaderRow(workbook, sheet, new String[]{"SKU", "Product Name", "Category", "Quantity", "Unit Price", "Total Value", "Reorder Level", "Low Stock"});

            List<Inventory> items = inventoryService.findAll();
            int rowIdx = 1;
            for (Inventory item : items) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(item.getSku());
                row.createCell(1).setCellValue(item.getProductName());
                row.createCell(2).setCellValue(item.getCategory());
                row.createCell(3).setCellValue(item.getQuantity());
                row.createCell(4).setCellValue(item.getUnitPrice().doubleValue());
                row.createCell(5).setCellValue(item.getTotalValue().doubleValue());
                row.createCell(6).setCellValue(item.getReorderLevel());
                row.createCell(7).setCellValue(item.isLowStock() ? "YES" : "NO");
            }
            autoSizeColumns(sheet, 8);
            workbook.write(out);
            return out.toByteArray();
        }
    }

    private void createHeaderRow(Workbook workbook, Sheet sheet, String[] headers) {
        Row headerRow = sheet.createRow(0);
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(style);
        }
    }

    private void autoSizeColumns(Sheet sheet, int count) {
        for (int i = 0; i < count; i++) {
            sheet.autoSizeColumn(i);
        }
    }
}
