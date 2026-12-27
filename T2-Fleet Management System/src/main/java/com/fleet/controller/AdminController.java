package com.fleet.controller;

import com.fleet.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final VehicleService vehicleService;
    private final DriverService driverService;
    private final MaintenanceService maintenanceService;
    private final FuelService fuelService;
    private final ReportService reportService;

    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("totalUsers", userService.findAll().size());
        model.addAttribute("totalVehicles", vehicleService.countAll());
        model.addAttribute("totalDrivers", driverService.countAll());
        model.addAttribute("totalFuelCost", fuelService.getTotalFuelCost());
        model.addAttribute("totalMaintenanceCost", maintenanceService.getTotalMaintenanceCost());
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String manageUsers(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users";
    }

    @PostMapping("/users/role/{id}")
    public String updateUserRole(@PathVariable Long id, @RequestParam String role, RedirectAttributes redirectAttributes) {
        userService.updateRole(id, role);
        redirectAttributes.addFlashAttribute("success", "User role updated.");
        return "redirect:/admin/users";
    }

    @GetMapping("/reports")
    public String reportsPage(Model model) {
        model.addAttribute("totalVehicles", vehicleService.countAll());
        model.addAttribute("totalFuelUsed", fuelService.getTotalFuelUsed());
        model.addAttribute("totalFuelCost", fuelService.getTotalFuelCost());
        model.addAttribute("totalMaintenanceCost", maintenanceService.getTotalMaintenanceCost());
        return "admin/reports";
    }

    @GetMapping("/reports/csv")
    public ResponseEntity<byte[]> downloadCsvReport() {
        byte[] data = reportService.generateCsvReport();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=fleetpro-report.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(data);
    }

    @GetMapping("/reports/pdf")
    public ResponseEntity<byte[]> downloadPdfReport() {
        byte[] data = reportService.generatePdfReport();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=fleetpro-report.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(data);
    }
}
