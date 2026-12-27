package com.supplychain.controller;

import com.supplychain.config.AppConfig;
import com.supplychain.service.InventoryService;
import com.supplychain.service.OrderService;
import com.supplychain.service.SupplierService;
import com.supplychain.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final SupplierService supplierService;
    private final InventoryService inventoryService;
    private final OrderService orderService;
    private final AppConfig appConfig;

    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("totalUsers", userService.findAll().size());
        model.addAttribute("totalSuppliers", supplierService.findAll().size());
        model.addAttribute("totalInventoryItems", inventoryService.findAll().size());
        model.addAttribute("totalOrders", orderService.findAllOrders().size());
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String manageUsers(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String updateUserRole(@PathVariable Long id,
                                 @RequestParam String role,
                                 RedirectAttributes redirectAttributes) {
        userService.updateUserRole(id, role);
        redirectAttributes.addFlashAttribute("successMessage", "User role updated.");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userService.deleteUser(id);
        redirectAttributes.addFlashAttribute("successMessage", "User deleted.");
        return "redirect:/admin/users";
    }

    @GetMapping("/settings")
    public String settings(Model model) {
        model.addAttribute("appConfig", appConfig);
        return "admin/settings";
    }
}
