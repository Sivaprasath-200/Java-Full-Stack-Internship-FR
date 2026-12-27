package com.fulfillment.controller;

import com.fulfillment.model.Return;
import com.fulfillment.service.OrderService;
import com.fulfillment.service.ReturnService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/returns")
@RequiredArgsConstructor
public class ReturnController {

    private final ReturnService returnService;
    private final OrderService orderService;

    @GetMapping
    public String listReturns(Model model) {
        model.addAttribute("returns", returnService.findAll());
        return "returns/list";
    }

    @GetMapping("/create")
    public String showCreateReturn(Model model) {
        model.addAttribute("orders", orderService.findAll());
        return "returns/create";
    }

    @PostMapping("/create")
    public String createReturn(@RequestParam Long orderId,
                               @RequestParam String returnReason,
                               @RequestParam(required = false) BigDecimal refundAmount,
                               @RequestParam(required = false) String notes,
                               RedirectAttributes redirectAttributes) {
        returnService.createReturn(orderId, returnReason, refundAmount, notes);
        redirectAttributes.addFlashAttribute("success", "Return request created!");
        return "redirect:/returns";
    }

    @GetMapping("/{id}/process")
    public String showProcessReturn(@PathVariable Long id, Model model) {
        Return ret = returnService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Return not found: " + id));
        model.addAttribute("ret", ret);
        return "returns/process";
    }

    @PostMapping("/{id}/process")
    public String processReturn(@PathVariable Long id,
                                @RequestParam String status,
                                @RequestParam(required = false) BigDecimal refundAmount,
                                @RequestParam(required = false) String notes,
                                RedirectAttributes redirectAttributes) {
        returnService.processReturn(id, status, refundAmount, notes);
        redirectAttributes.addFlashAttribute("success", "Return status updated to " + status);
        return "redirect:/returns";
    }
}
