package com.fulfillment.controller;

import com.fulfillment.model.Inventory;
import com.fulfillment.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    public String listInventory(Model model) {
        model.addAttribute("inventoryList", inventoryService.findAll());
        model.addAttribute("lowStockItems", inventoryService.findLowStockItems());
        model.addAttribute("newItem", new Inventory());
        return "warehouse/inventory";
    }

    @PostMapping("/save")
    public String saveInventory(@Valid @ModelAttribute("newItem") Inventory inventory,
                                BindingResult result,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Invalid inventory data.");
            return "redirect:/inventory";
        }
        inventoryService.saveInventory(inventory);
        redirectAttributes.addFlashAttribute("success", "Inventory item saved!");
        return "redirect:/inventory";
    }

    @PostMapping("/{id}/adjust")
    public String adjustStock(@PathVariable Long id,
                              @RequestParam int delta,
                              RedirectAttributes redirectAttributes) {
        inventoryService.adjustStock(id, delta);
        redirectAttributes.addFlashAttribute("success", "Stock adjusted!");
        return "redirect:/inventory";
    }
}
