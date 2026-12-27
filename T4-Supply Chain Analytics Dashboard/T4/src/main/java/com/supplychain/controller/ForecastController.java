package com.supplychain.controller;

import com.supplychain.model.Forecast;
import com.supplychain.model.Inventory;
import com.supplychain.service.ForecastService;
import com.supplychain.service.InventoryService;
import com.supplychain.util.ForecastConfidence;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/forecasts")
@RequiredArgsConstructor
public class ForecastController {

    private final ForecastService forecastService;
    private final InventoryService inventoryService;

    @GetMapping
    public String listForecasts(Model model) {
        model.addAttribute("forecasts", forecastService.getAllForecastDtos());
        model.addAttribute("avgAccuracy", forecastService.getAverageForecastAccuracy());
        return "forecasts/list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("forecast", new Forecast());
        model.addAttribute("products", inventoryService.findAll());
        model.addAttribute("confidences", ForecastConfidence.values());
        return "forecasts/create";
    }

    @PostMapping("/create")
    public String createForecast(@ModelAttribute("forecast") Forecast forecast,
                                 @RequestParam("productId") Long productId,
                                 RedirectAttributes redirectAttributes) {
        Inventory product = inventoryService.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid product ID: " + productId));
        forecast.setProduct(product);
        forecastService.save(forecast);
        redirectAttributes.addFlashAttribute("successMessage", "Demand forecast created.");
        return "redirect:/forecasts";
    }

    @GetMapping("/accuracy")
    public String accuracyComparison(Model model) {
        model.addAttribute("forecasts", forecastService.getAllForecastDtos());
        model.addAttribute("avgAccuracy", forecastService.getAverageForecastAccuracy());
        return "forecasts/accuracy";
    }

    @PostMapping("/delete/{id}")
    public String deleteForecast(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        forecastService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Forecast deleted.");
        return "redirect:/forecasts";
    }
}
