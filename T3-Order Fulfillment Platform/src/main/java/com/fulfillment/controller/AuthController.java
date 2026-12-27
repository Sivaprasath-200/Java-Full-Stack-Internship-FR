package com.fulfillment.controller;

import com.fulfillment.model.User;
import com.fulfillment.service.*;
import com.fulfillment.util.OrderStatus;
import com.fulfillment.util.PickingStatus;
import com.fulfillment.util.ShippingStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final OrderService orderService;
    private final PickingService pickingService;
    private final ShippingService shippingService;
    private final InventoryService inventoryService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") User user,
                               BindingResult result,
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "register";
        }
        try {
            userService.registerUser(user);
            redirectAttributes.addFlashAttribute("success", "Registration successful! Please log in.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/register";
        }
    }

    @GetMapping("/forgot-password")
    public String showForgotPassword() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam String email,
                                        @RequestParam String newPassword,
                                        RedirectAttributes redirectAttributes) {
        try {
            userService.resetPassword(email, newPassword);
            redirectAttributes.addFlashAttribute("success", "Password reset successfully. You can now log in.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/forgot-password";
        }
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        model.addAttribute("totalOrders", orderService.countAll());
        model.addAttribute("pendingOrders", orderService.countByStatus(OrderStatus.PENDING));
        model.addAttribute("inTransitOrders", orderService.countByStatus(OrderStatus.IN_TRANSIT));
        model.addAttribute("deliveredOrders", orderService.countByStatus(OrderStatus.DELIVERED));
        model.addAttribute("recentOrders", orderService.findAll().stream().limit(8).toList());
        model.addAttribute("lowStockItems", inventoryService.findLowStockItems());

        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        boolean isWarehouse = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_WAREHOUSE"));
        boolean isShipper = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_SHIPPER"));

        if (isAdmin) {
            model.addAttribute("pendingPickings", pickingService.countByStatus(PickingStatus.PENDING));
            model.addAttribute("activeShipments", shippingService.countByStatus(ShippingStatus.IN_TRANSIT));
            return "dashboard/admin";
        } else if (isWarehouse) {
            model.addAttribute("pickingLists", pickingService.findAll().stream().limit(8).toList());
            model.addAttribute("pendingPickings", pickingService.countByStatus(PickingStatus.PENDING));
            return "dashboard/warehouse";
        } else if (isShipper) {
            model.addAttribute("shipments", shippingService.findAll().stream().limit(8).toList());
            model.addAttribute("activeShipments", shippingService.countByStatus(ShippingStatus.IN_TRANSIT));
            return "dashboard/shipper";
        }
        return "dashboard/admin";
    }
}
