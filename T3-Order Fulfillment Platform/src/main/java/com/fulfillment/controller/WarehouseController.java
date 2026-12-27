package com.fulfillment.controller;

import com.fulfillment.dto.WarehouseDto;
import com.fulfillment.model.WarehouseZone;
import com.fulfillment.service.InventoryService;
import com.fulfillment.service.WarehouseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/warehouse")
@RequiredArgsConstructor
public class WarehouseController {

    private final WarehouseService warehouseService;
    private final InventoryService inventoryService;

    @GetMapping("/locations")
    public String listLocations(@RequestParam(required = false) String zone, Model model) {
        model.addAttribute("locations", zone != null && !zone.isBlank()
                ? warehouseService.findByZone(zone)
                : warehouseService.findAllLocations());
        model.addAttribute("zones", warehouseService.findAllZones());
        model.addAttribute("selectedZone", zone);
        return "warehouse/locations";
    }

    @GetMapping("/zones")
    public String listZones(Model model) {
        model.addAttribute("zones", warehouseService.findAllZones());
        model.addAttribute("newZone", new WarehouseZone());
        return "warehouse/zones";
    }

    @PostMapping("/zones")
    public String saveZone(@Valid @ModelAttribute("newZone") WarehouseZone zone,
                           BindingResult result,
                           RedirectAttributes redirectAttributes) {
        if (!result.hasErrors()) {
            warehouseService.saveZone(zone);
            redirectAttributes.addFlashAttribute("success", "Warehouse zone saved!");
        }
        return "redirect:/warehouse/zones";
    }

    @GetMapping("/inventory")
    public String warehouseInventory(Model model) {
        model.addAttribute("inventoryList", inventoryService.findAll());
        model.addAttribute("lowStockItems", inventoryService.findLowStockItems());
        return "warehouse/inventory";
    }

    @GetMapping("/manage")
    public String manageLocations(@RequestParam(required = false) Long id, Model model) {
        WarehouseDto dto = id != null
                ? warehouseService.findLocationById(id)
                    .map(l -> WarehouseDto.builder()
                            .id(l.getId())
                            .zone(l.getZone())
                            .aisle(l.getAisle())
                            .shelf(l.getShelf())
                            .bin(l.getBin())
                            .productSku(l.getProductSku())
                            .quantity(l.getQuantity())
                            .maxCapacity(l.getMaxCapacity())
                            .build())
                    .orElse(new WarehouseDto())
                : new WarehouseDto();
        model.addAttribute("warehouseDto", dto);
        model.addAttribute("zones", warehouseService.findAllZones());
        return "warehouse/manage";
    }

    @PostMapping("/manage")
    public String saveLocation(@Valid @ModelAttribute("warehouseDto") WarehouseDto dto,
                               BindingResult result,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        if (result.hasErrors()) {
            model.addAttribute("zones", warehouseService.findAllZones());
            return "warehouse/manage";
        }
        warehouseService.saveLocation(dto);
        redirectAttributes.addFlashAttribute("success", "Warehouse location saved!");
        return "redirect:/warehouse/locations";
    }

    @PostMapping("/locations/{id}/delete")
    public String deleteLocation(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        warehouseService.deleteLocation(id);
        redirectAttributes.addFlashAttribute("success", "Location deleted!");
        return "redirect:/warehouse/locations";
    }
}
