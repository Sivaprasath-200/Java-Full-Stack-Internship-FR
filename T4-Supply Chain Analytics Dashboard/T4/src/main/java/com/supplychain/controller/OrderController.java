package com.supplychain.controller;

import com.supplychain.config.AppConfig;
import com.supplychain.model.Order;
import com.supplychain.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final AppConfig appConfig;

    @GetMapping
    public String listOrders(Model model) {
        model.addAttribute("orders", orderService.findAllOrders());
        model.addAttribute("shipments", orderService.findAllShipments());
        model.addAttribute("currency", appConfig.getCurrency());
        return "orders/list";
    }

    @GetMapping("/{id}")
    public String viewOrderDetail(@PathVariable Long id, Model model) {
        Order order = orderService.findOrderById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid order ID: " + id));
        model.addAttribute("order", order);
        model.addAttribute("shipments", orderService.findShipmentsByOrderId(id));
        model.addAttribute("currency", appConfig.getCurrency());
        return "orders/detail";
    }
}
