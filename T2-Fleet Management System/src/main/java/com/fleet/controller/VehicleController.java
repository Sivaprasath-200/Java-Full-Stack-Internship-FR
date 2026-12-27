package com.fleet.controller;

import com.fleet.dto.VehicleDto;
import com.fleet.model.Vehicle;
import com.fleet.service.FuelService;
import com.fleet.service.MaintenanceService;
import com.fleet.service.VehicleService;
import com.fleet.util.VehicleStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/vehicles")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;
    private final MaintenanceService maintenanceService;
    private final FuelService fuelService;

    @GetMapping
    public String listVehicles(@RequestParam(required = false) String keyword,
                               @RequestParam(required = false) VehicleStatus status,
                               Model model) {
        model.addAttribute("vehicles", vehicleService.search(keyword, status));
        model.addAttribute("statuses", VehicleStatus.values());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedStatus", status);
        return "vehicles/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("vehicleDto", new VehicleDto());
        model.addAttribute("statuses", VehicleStatus.values());
        return "vehicles/add";
    }

    @PostMapping("/add")
    public String addVehicle(@Valid @ModelAttribute("vehicleDto") VehicleDto dto,
                             BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("statuses", VehicleStatus.values());
            return "vehicles/add";
        }
        vehicleService.saveFromDto(dto);
        redirectAttributes.addFlashAttribute("success", "Vehicle added successfully.");
        return "redirect:/vehicles";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Vehicle v = vehicleService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found"));
        VehicleDto dto = new VehicleDto();
        dto.setId(v.getId());
        dto.setRegistrationNumber(v.getRegistrationNumber());
        dto.setMake(v.getMake());
        dto.setModel(v.getModel());
        dto.setYear(v.getYear());
        dto.setFuelType(v.getFuelType());
        dto.setMileage(v.getMileage());
        dto.setStatus(v.getStatus());
        dto.setCapacity(v.getCapacity());
        dto.setPurchaseDate(v.getPurchaseDate());

        model.addAttribute("vehicleDto", dto);
        model.addAttribute("statuses", VehicleStatus.values());
        return "vehicles/edit";
    }

    @PostMapping("/edit/{id}")
    public String updateVehicle(@PathVariable Long id,
                                @Valid @ModelAttribute("vehicleDto") VehicleDto dto,
                                BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("statuses", VehicleStatus.values());
            return "vehicles/edit";
        }
        dto.setId(id);
        vehicleService.saveFromDto(dto);
        redirectAttributes.addFlashAttribute("success", "Vehicle updated successfully.");
        return "redirect:/vehicles";
    }

    @GetMapping("/detail/{id}")
    public String viewVehicleDetail(@PathVariable Long id, Model model) {
        Vehicle vehicle = vehicleService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found"));
        model.addAttribute("vehicle", vehicle);
        model.addAttribute("maintenanceRecords", maintenanceService.findByVehicleId(id));
        model.addAttribute("fuelRecords", fuelService.findByVehicleId(id));
        model.addAttribute("fuelEfficiency", fuelService.getVehicleFuelEfficiency(id));
        model.addAttribute("insuranceRecords", maintenanceService.findInsuranceByVehicle(id));
        return "vehicles/detail";
    }

    @PostMapping("/delete/{id}")
    public String deleteVehicle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        vehicleService.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Vehicle deleted.");
        return "redirect:/vehicles";
    }
}
