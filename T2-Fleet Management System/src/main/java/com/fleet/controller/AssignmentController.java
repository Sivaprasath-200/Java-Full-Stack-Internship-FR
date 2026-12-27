package com.fleet.controller;

import com.fleet.service.AssignmentService;
import com.fleet.service.DriverService;
import com.fleet.service.VehicleService;
import com.fleet.util.DriverStatus;
import com.fleet.util.VehicleStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;

@Controller
@RequestMapping("/assignments")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;
    private final DriverService driverService;
    private final VehicleService vehicleService;

    @GetMapping
    public String listAssignments(Model model) {
        model.addAttribute("assignments", assignmentService.findAll());
        return "assignments/list";
    }

    @GetMapping("/assign")
    public String showAssignForm(Model model) {
        model.addAttribute("drivers", driverService.findByStatus(DriverStatus.AVAILABLE));
        model.addAttribute("vehicles", vehicleService.findByStatus(VehicleStatus.ACTIVE));
        return "assignments/assign";
    }

    @PostMapping("/assign")
    public String assignDriver(@RequestParam Long driverId,
                               @RequestParam Long vehicleId,
                               @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate assignedDate,
                               @RequestParam(required = false) String notes,
                               RedirectAttributes redirectAttributes) {
        assignmentService.assignDriver(driverId, vehicleId, assignedDate, notes);
        redirectAttributes.addFlashAttribute("success", "Driver assigned to vehicle.");
        return "redirect:/assignments";
    }

    @PostMapping("/complete/{id}")
    public String completeAssignment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        assignmentService.completeAssignment(id);
        redirectAttributes.addFlashAttribute("success", "Assignment marked as completed.");
        return "redirect:/assignments";
    }
}
