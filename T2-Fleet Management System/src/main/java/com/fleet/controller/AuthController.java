package com.fleet.controller;

import com.fleet.model.User;
import com.fleet.service.*;
import com.fleet.util.DriverStatus;
import com.fleet.util.VehicleStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final VehicleService vehicleService;
    private final DriverService driverService;
    private final MaintenanceService maintenanceService;
    private final FuelService fuelService;

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") User user, RedirectAttributes redirectAttributes) {
        try {
            userService.registerUser(user);
            redirectAttributes.addFlashAttribute("success", "Registration successful! Please sign in.");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/register";
        }
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalVehicles", vehicleService.countAll());
        model.addAttribute("activeVehicles", vehicleService.countByStatus(VehicleStatus.ACTIVE));
        model.addAttribute("activeDrivers", driverService.countByStatus(DriverStatus.AVAILABLE)
                + driverService.countByStatus(DriverStatus.ON_DUTY));
        model.addAttribute("pendingMaintenance", maintenanceService.countPending());
        model.addAttribute("totalFuelUsed", fuelService.getTotalFuelUsed());
        double totalCost = fuelService.getTotalFuelCost() + maintenanceService.getTotalMaintenanceCost();
        model.addAttribute("totalCost", Math.round(totalCost * 100.0) / 100.0);
        model.addAttribute("fuelCost", fuelService.getTotalFuelCost());
        model.addAttribute("maintenanceCost", maintenanceService.getTotalMaintenanceCost());

        model.addAttribute("recentVehicles", vehicleService.findAll().stream().limit(5).toList());
        model.addAttribute("recentDrivers", driverService.findAll().stream().limit(5).toList());
        model.addAttribute("recentMaintenance", maintenanceService.findAll().stream().limit(5).toList());
        return "dashboard/index";
    }
}
