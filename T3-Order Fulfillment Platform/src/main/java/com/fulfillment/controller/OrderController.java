package com.fulfillment.controller;

import com.fulfillment.dto.OrderDto;
import com.fulfillment.model.Order;
import com.fulfillment.service.OrderService;
import com.fulfillment.util.OrderStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    public String listOrders(@RequestParam(required = false) String keyword,
                             @RequestParam(required = false) OrderStatus status,
                             Model model) {
        List<Order> orders;
        if (keyword != null && !keyword.isBlank()) {
            orders = orderService.searchOrders(keyword);
        } else if (status != null) {
            orders = orderService.findByStatus(status);
        } else {
            orders = orderService.findAll();
        }
        model.addAttribute("orders", orders);
        model.addAttribute("statuses", OrderStatus.values());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedStatus", status);
        return "orders/list";
    }

    @GetMapping("/{id}")
    public String orderDetail(@PathVariable Long id, Model model) {
        Order order = orderService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));
        model.addAttribute("order", order);
        model.addAttribute("statuses", OrderStatus.values());
        return "orders/detail";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        OrderDto dto = new OrderDto();
        dto.getItems().add(new OrderDto.OrderItemDto());
        model.addAttribute("orderDto", dto);
        return "orders/create";
    }

    @PostMapping("/create")
    public String createOrder(@Valid @ModelAttribute("orderDto") OrderDto orderDto,
                              BindingResult result,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "orders/create";
        }
        Order created = orderService.createOrder(orderDto);
        redirectAttributes.addFlashAttribute("success", "Order " + created.getOrderNumber() + " created successfully!");
        return "redirect:/orders/" + created.getId();
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Order order = orderService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));
        OrderDto dto = OrderDto.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .customerName(order.getCustomerName())
                .customerEmail(order.getCustomerEmail())
                .customerPhone(order.getCustomerPhone())
                .shippingAddress(order.getShippingAddress())
                .notes(order.getNotes())
                .build();
        model.addAttribute("orderDto", dto);
        return "orders/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateOrder(@PathVariable Long id,
                              @Valid @ModelAttribute("orderDto") OrderDto orderDto,
                              BindingResult result,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "orders/edit";
        }
        orderService.updateOrder(id, orderDto);
        redirectAttributes.addFlashAttribute("success", "Order updated successfully!");
        return "redirect:/orders/" + id;
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam OrderStatus status,
                               RedirectAttributes redirectAttributes) {
        orderService.updateStatus(id, status);
        redirectAttributes.addFlashAttribute("success", "Order status updated to " + status.getDisplayName());
        return "redirect:/orders/" + id;
    }

    @PostMapping("/{id}/delete")
    public String deleteOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        orderService.deleteOrder(id);
        redirectAttributes.addFlashAttribute("success", "Order deleted successfully!");
        return "redirect:/orders";
    }
}
