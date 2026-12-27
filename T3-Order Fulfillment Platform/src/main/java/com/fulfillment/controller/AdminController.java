package com.fulfillment.controller;

import com.fulfillment.model.Carrier;
import com.fulfillment.model.User;
import com.fulfillment.repository.CarrierRepository;
import com.fulfillment.service.*;
import com.fulfillment.util.OrderStatus;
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
    private final OrderService orderService;
    private final PickingService pickingService;
    private final ShippingService shippingService;
    private final InventoryService inventoryService;
    private final CarrierRepository carrierRepository;

    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("totalOrders", orderService.countAll());
        model.addAttribute("pendingOrders", orderService.countByStatus(OrderStatus.PENDING));
        model.addAttribute("inTransitOrders", orderService.countByStatus(OrderStatus.IN_TRANSIT));
        model.addAttribute("deliveredOrders", orderService.countByStatus(OrderStatus.DELIVERED));
        model.addAttribute("recentOrders", orderService.findAll().stream().limit(10).toList());
        model.addAttribute("lowStockItems", inventoryService.findLowStockItems());
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String updateUserRole(@PathVariable Long id,
                                 @RequestParam String role,
                                 RedirectAttributes redirectAttributes) {
        User user = userService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
        user.setRole(role);
        userService.updateUser(id, user);
        redirectAttributes.addFlashAttribute("success", "User role updated!");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userService.deleteUser(id);
        redirectAttributes.addFlashAttribute("success", "User deleted!");
        return "redirect:/admin/users";
    }

    @GetMapping("/reports")
    public String reports(Model model) {
        model.addAttribute("totalOrders", orderService.countAll());
        model.addAttribute("pendingOrders", orderService.countByStatus(OrderStatus.PENDING));
        model.addAttribute("pickingOrders", orderService.countByStatus(OrderStatus.PICKING));
        model.addAttribute("packedOrders", orderService.countByStatus(OrderStatus.PACKED));
        model.addAttribute("shippedOrders", orderService.countByStatus(OrderStatus.SHIPPED));
        model.addAttribute("deliveredOrders", orderService.countByStatus(OrderStatus.DELIVERED));
        model.addAttribute("cancelledOrders", orderService.countByStatus(OrderStatus.CANCELLED));
        model.addAttribute("lowStockItems", inventoryService.findLowStockItems());
        return "admin/reports";
    }

    @GetMapping("/carriers")
    public String listCarriers(Model model) {
        model.addAttribute("carriers", carrierRepository.findAll());
        model.addAttribute("newCarrier", new Carrier());
        return "admin/carriers";
    }

    @PostMapping("/carriers")
    public String saveCarrier(@ModelAttribute("newCarrier") Carrier carrier,
                              RedirectAttributes redirectAttributes) {
        carrierRepository.save(carrier);
        redirectAttributes.addFlashAttribute("success", "Carrier saved!");
        return "redirect:/admin/carriers";
    }

    @GetMapping("/settings")
    public String settings() {
        return "admin/settings";
    }
}
