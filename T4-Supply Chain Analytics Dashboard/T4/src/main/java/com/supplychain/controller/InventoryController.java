package com.supplychain.controller;

import com.supplychain.config.AppConfig;
import com.supplychain.model.Inventory;
import com.supplychain.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;
    private final AppConfig appConfig;

    @GetMapping
    public String listInventory(Model model) {
        model.addAttribute("items", inventoryService.findAll());
        model.addAttribute("lowStockCount", inventoryService.findLowStockItems().size());
        model.addAttribute("totalValue", inventoryService.getTotalInventoryValue());
        model.addAttribute("currency", appConfig.getCurrency());
        return "inventory/list";
    }

    @GetMapping("/{id}")
    public String viewInventoryDetail(@PathVariable Long id, Model model) {
        Inventory item = inventoryService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid inventory ID: " + id));
        model.addAttribute("item", item);
        model.addAttribute("currency", appConfig.getCurrency());
        return "inventory/detail";
    }

    @PostMapping("/{id}/update-stock")
    public String updateStock(@PathVariable Long id,
                              @RequestParam Integer quantity,
                              RedirectAttributes redirectAttributes) {
        Inventory item = inventoryService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid inventory ID: " + id));
        item.setQuantity(Math.max(0, quantity));
        inventoryService.save(item);
        redirectAttributes.addFlashAttribute("successMessage", "Stock updated for " + item.getSku());
        return "redirect:/inventory/" + id;
    }
}
