package com.fleet.controller;

import com.fleet.dto.DriverDto;
import com.fleet.model.Driver;
import com.fleet.service.AssignmentService;
import com.fleet.service.DriverService;
import com.fleet.service.UserService;
import com.fleet.util.DriverStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/drivers")
@RequiredArgsConstructor
public class DriverController {

    private final DriverService driverService;
    private final UserService userService;
    private final AssignmentService assignmentService;

    @GetMapping
    public String listDrivers(Model model) {
        model.addAttribute("drivers", driverService.findAll());
        return "drivers/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("driverDto", new DriverDto());
        model.addAttribute("users", userService.findByRole("DRIVER"));
        model.addAttribute("statuses", DriverStatus.values());
        return "drivers/add";
    }

    @PostMapping("/add")
    public String addDriver(@Valid @ModelAttribute("driverDto") DriverDto dto,
                            BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("users", userService.findByRole("DRIVER"));
            model.addAttribute("statuses", DriverStatus.values());
            return "drivers/add";
        }
        driverService.saveFromDto(dto);
        redirectAttributes.addFlashAttribute("success", "Driver profile created.");
        return "redirect:/drivers";
    }

    @GetMapping("/detail/{id}")
    public String viewDriverDetail(@PathVariable Long id, Model model) {
        Driver driver = driverService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Driver not found"));
        model.addAttribute("driver", driver);
        model.addAttribute("assignments", assignmentService.findByDriverId(id));
        return "drivers/detail";
    }
}
