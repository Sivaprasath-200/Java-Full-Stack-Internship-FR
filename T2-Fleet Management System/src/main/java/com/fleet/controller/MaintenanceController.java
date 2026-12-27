package com.fleet.controller;

import com.fleet.dto.MaintenanceDto;
import com.fleet.service.MaintenanceService;
import com.fleet.service.VehicleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/maintenance")
@RequiredArgsConstructor
public class MaintenanceController {

    private final MaintenanceService maintenanceService;
    private final VehicleService vehicleService;

    @GetMapping
    public String listMaintenance(Model model) {
        model.addAttribute("records", maintenanceService.findAll());
        model.addAttribute("reminders", maintenanceService.findPendingReminders());
        model.addAttribute("insuranceRecords", maintenanceService.findAllInsurance());
        return "maintenance/list";
    }

    @GetMapping("/schedule")
    public String showScheduleForm(Model model) {
        model.addAttribute("maintenanceDto", new MaintenanceDto());
        model.addAttribute("vehicles", vehicleService.findAll());
        return "maintenance/schedule";
    }

    @PostMapping("/schedule")
    public String scheduleMaintenance(@Valid @ModelAttribute("maintenanceDto") MaintenanceDto dto,
                                      BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("vehicles", vehicleService.findAll());
            return "maintenance/schedule";
        }
        maintenanceService.saveFromDto(dto);
        redirectAttributes.addFlashAttribute("success", "Maintenance scheduled.");
        return "redirect:/maintenance";
    }

    @GetMapping("/record/{id}")
    public String viewRecord(@PathVariable Long id, Model model) {
        model.addAttribute("record", maintenanceService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Record not found")));
        return "maintenance/record";
    }

    @PostMapping("/status/{id}")
    public String updateStatus(@PathVariable Long id, @RequestParam String status, RedirectAttributes redirectAttributes) {
        maintenanceService.updateStatus(id, status);
        redirectAttributes.addFlashAttribute("success", "Maintenance status updated.");
        return "redirect:/maintenance";
    }
}
