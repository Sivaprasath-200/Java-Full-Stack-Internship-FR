package com.fleet.controller;

import com.fleet.service.DriverService;
import com.fleet.service.FuelService;
import com.fleet.service.VehicleService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;

@Controller
@RequestMapping("/fuel")
@RequiredArgsConstructor
public class FuelController {

    private final FuelService fuelService;
    private final VehicleService vehicleService;
    private final DriverService driverService;

    @GetMapping
    public String listFuel(Model model) {
        model.addAttribute("fuelRecords", fuelService.findAll());
        model.addAttribute("totalFuelUsed", fuelService.getTotalFuelUsed());
        model.addAttribute("totalFuelCost", fuelService.getTotalFuelCost());
        return "fuel/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("vehicles", vehicleService.findAll());
        model.addAttribute("drivers", driverService.findAll());
        return "fuel/add";
    }

    @PostMapping("/add")
    public String addFuelRecord(@RequestParam Long vehicleId,
                                @RequestParam(required = false) Long driverId,
                                @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fuelDate,
                                @RequestParam Double fuelAmount,
                                @RequestParam Double cost,
                                @RequestParam(required = false) String fuelType,
                                @RequestParam Double odometerReading,
                                RedirectAttributes redirectAttributes) {
        fuelService.logFuel(vehicleId, driverId, fuelDate, fuelAmount, cost, fuelType, odometerReading);
        redirectAttributes.addFlashAttribute("success", "Fuel fill-up logged successfully.");
        return "redirect:/fuel";
    }
}
