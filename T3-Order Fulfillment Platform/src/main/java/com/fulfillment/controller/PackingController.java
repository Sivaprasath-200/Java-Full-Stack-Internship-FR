package com.fulfillment.controller;

import com.fulfillment.model.Order;
import com.fulfillment.model.Packing;
import com.fulfillment.model.User;
import com.fulfillment.service.OrderService;
import com.fulfillment.service.PackingService;
import com.fulfillment.service.UserService;
import com.fulfillment.util.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/packing")
@RequiredArgsConstructor
public class PackingController {

    private final PackingService packingService;
    private final OrderService orderService;
    private final UserService userService;

    @GetMapping
    public String listPacking(Model model) {
        model.addAttribute("packings", packingService.findAll());
        model.addAttribute("readyToPackOrders", orderService.findByStatus(OrderStatus.PICKING));
        return "packing/list";
    }

    @GetMapping("/pack/{orderId}")
    public String showPackForm(@PathVariable Long orderId, Model model) {
        Order order = orderService.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        model.addAttribute("order", order);
        return "packing/pack";
    }

    @PostMapping("/pack/{orderId}")
    public String packOrder(@PathVariable Long orderId,
                            @RequestParam BigDecimal packageWeight,
                            @RequestParam(required = false) BigDecimal dimensionsLength,
                            @RequestParam(required = false) BigDecimal dimensionsWidth,
                            @RequestParam(required = false) BigDecimal dimensionsHeight,
                            @RequestParam String carrier,
                            @RequestParam(required = false) String packingSlip,
                            Authentication auth,
                            RedirectAttributes redirectAttributes) {
        Long userId = userService.findByEmail(auth.getName()).map(User::getId).orElse(null);
        Packing packing = packingService.packOrder(orderId, userId, packageWeight,
                dimensionsLength, dimensionsWidth, dimensionsHeight, carrier, packingSlip);
        redirectAttributes.addFlashAttribute("success", "Order packed and ready for shipping!");
        return "redirect:/packing/" + packing.getId();
    }

    @GetMapping("/{id}")
    public String packingDetail(@PathVariable Long id, Model model) {
        Packing packing = packingService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Packing record not found: " + id));
        model.addAttribute("packing", packing);
        return "packing/detail";
    }
}
