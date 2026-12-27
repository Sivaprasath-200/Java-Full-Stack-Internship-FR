package com.fleet.controller;

import com.fleet.model.Route;
import com.fleet.service.RouteService;
import com.fleet.util.FuelUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;

@Controller
@RequestMapping("/routes")
@RequiredArgsConstructor
public class RouteController {

    private final RouteService routeService;

    @GetMapping
    public String listRoutes(Model model) {
        model.addAttribute("routes", routeService.findAll());
        model.addAttribute("newRoute", new Route());
        return "routes/list";
    }

    @PostMapping("/add")
    public String addRoute(@ModelAttribute("newRoute") Route route, RedirectAttributes redirectAttributes) {
        routeService.save(route);
        redirectAttributes.addFlashAttribute("success", "Route added successfully.");
        return "redirect:/routes";
    }

    @GetMapping("/optimize")
    public String optimizeRoutes(@RequestParam(required = false) String start,
                                 @RequestParam(required = false) String end,
                                 @RequestParam(defaultValue = "distance") String criteria,
                                 @RequestParam(defaultValue = "10.0") Double avgKmPerLiter,
                                 @RequestParam(defaultValue = "1.25") Double pricePerLiter,
                                 Model model) {
        List<Route> optimized = routeService.getOptimizedRoutes(start, end, criteria);
        model.addAttribute("routes", optimized);
        model.addAttribute("bestRoute", optimized.isEmpty() ? null : optimized.get(0));
        model.addAttribute("start", start);
        model.addAttribute("end", end);
        model.addAttribute("criteria", criteria);
        model.addAttribute("avgKmPerLiter", avgKmPerLiter);
        model.addAttribute("pricePerLiter", pricePerLiter);
        model.addAttribute("fuelUtils", FuelUtils.class);
        return "routes/optimize";
    }
}
