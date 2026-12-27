package com.fleet.controller;

import com.fleet.dto.TripDto;
import com.fleet.service.DriverService;
import com.fleet.service.RouteService;
import com.fleet.service.TripService;
import com.fleet.service.VehicleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/trips")
@RequiredArgsConstructor
public class TripController {

    private final TripService tripService;
    private final VehicleService vehicleService;
    private final DriverService driverService;
    private final RouteService routeService;

    @GetMapping
    public String listTrips(Model model) {
        model.addAttribute("trips", tripService.findAll());
        return "trips/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("tripDto", new TripDto());
        model.addAttribute("vehicles", vehicleService.findAll());
        model.addAttribute("drivers", driverService.findAll());
        model.addAttribute("routes", routeService.findAll());
        return "trips/add";
    }

    @PostMapping("/add")
    public String addTrip(@Valid @ModelAttribute("tripDto") TripDto dto,
                          BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("vehicles", vehicleService.findAll());
            model.addAttribute("drivers", driverService.findAll());
            model.addAttribute("routes", routeService.findAll());
            return "trips/add";
        }
        tripService.saveFromDto(dto);
        redirectAttributes.addFlashAttribute("success", "Trip logged successfully.");
        return "redirect:/trips";
    }

    @PostMapping("/status/{id}")
    public String updateStatus(@PathVariable Long id, @RequestParam String status, RedirectAttributes redirectAttributes) {
        tripService.updateStatus(id, status);
        redirectAttributes.addFlashAttribute("success", "Trip status updated.");
        return "redirect:/trips";
    }
}
