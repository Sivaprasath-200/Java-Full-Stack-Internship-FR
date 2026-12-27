package com.fleet.service;

import com.fleet.model.FuelRecord;
import com.fleet.model.MaintenanceRecord;
import com.fleet.model.Vehicle;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final VehicleService vehicleService;
    private final FuelService fuelService;
    private final MaintenanceService maintenanceService;

    public byte[] generateCsvReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("FLEETPRO - Fleet Summary Report\n\n");
        sb.append("Total Vehicles,").append(vehicleService.countAll()).append("\n");
        sb.append("Total Fuel Used (L),").append(fuelService.getTotalFuelUsed()).append("\n");
        sb.append("Total Fuel Cost,").append(fuelService.getTotalFuelCost()).append("\n");
        sb.append("Total Maintenance Cost,").append(maintenanceService.getTotalMaintenanceCost()).append("\n\n");

        sb.append("Vehicles\n");
        sb.append("Registration,Make,Model,Year,Fuel Type,Mileage,Status\n");
        for (Vehicle v : vehicleService.findAll()) {
            sb.append(v.getRegistrationNumber()).append(",")
              .append(v.getMake()).append(",")
              .append(v.getModel()).append(",")
              .append(v.getYear()).append(",")
              .append(v.getFuelType()).append(",")
              .append(v.getMileage()).append(",")
              .append(v.getStatus().getLabel()).append("\n");
        }

        sb.append("\nMaintenance Records\n");
        sb.append("Vehicle,Type,Scheduled Date,Cost,Status\n");
        for (MaintenanceRecord m : maintenanceService.findAll()) {
            sb.append(m.getVehicle().getRegistrationNumber()).append(",")
              .append(m.getMaintenanceType()).append(",")
              .append(m.getScheduledDate()).append(",")
              .append(m.getCost()).append(",")
              .append(m.getStatus()).append("\n");
        }

        sb.append("\nFuel Records\n");
        sb.append("Vehicle,Date,Amount (L),Cost,Odometer\n");
        for (FuelRecord f : fuelService.findAll()) {
            sb.append(f.getVehicle().getRegistrationNumber()).append(",")
              .append(f.getFuelDate()).append(",")
              .append(f.getFuelAmount()).append(",")
              .append(f.getCost()).append(",")
              .append(f.getOdometerReading()).append("\n");
        }

        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    public byte[] generatePdfReport() {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.DARK_GRAY);
            Paragraph title = new Paragraph("FLEETPRO - Fleet Management Summary Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(16);
            document.add(title);

            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 11);
            document.add(new Paragraph("Total Vehicles: " + vehicleService.countAll(), bodyFont));
            document.add(new Paragraph("Total Fuel Used (L): " + fuelService.getTotalFuelUsed(), bodyFont));
            document.add(new Paragraph("Total Fuel Cost: $" + fuelService.getTotalFuelCost(), bodyFont));
            document.add(new Paragraph("Total Maintenance Cost: $" + maintenanceService.getTotalMaintenanceCost(), bodyFont));
            document.add(Chunk.NEWLINE);

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            String[] headers = {"Reg. No", "Make & Model", "Fuel Type", "Mileage (km)", "Status"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10)));
                cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                cell.setPadding(6);
                table.addCell(cell);
            }

            List<Vehicle> vehicles = vehicleService.findAll();
            for (Vehicle v : vehicles) {
                table.addCell(v.getRegistrationNumber());
                table.addCell(v.getMake() + " " + v.getModel());
                table.addCell(v.getFuelType());
                table.addCell(String.valueOf(v.getMileage()));
                table.addCell(v.getStatus().getLabel());
            }

            document.add(table);
            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PDF report", e);
        }
    }
}
