package com.fulfillment.controller;

import com.fulfillment.model.PickingList;
import com.fulfillment.service.OrderService;
import com.fulfillment.service.PickingService;
import com.fulfillment.service.UserService;
import com.fulfillment.util.OrderStatus;
import com.fulfillment.util.PickingStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/picking")
@RequiredArgsConstructor
public class PickingController {

    private final PickingService pickingService;
    private final OrderService orderService;
    private final UserService userService;

    @GetMapping
    public String listPicking(@RequestParam(required = false) PickingStatus status, Model model) {
        model.addAttribute("pickingLists", status != null
                ? pickingService.findByStatus(status)
                : pickingService.findAll());
        model.addAttribute("pendingOrders", orderService.findByStatus(OrderStatus.PENDING));
        model.addAttribute("warehouseStaff", userService.findByRole("WAREHOUSE"));
        return "picking/list";
    }

    @GetMapping("/completed")
    public String completedPicking(Model model) {
        model.addAttribute("pickingLists", pickingService.findByStatus(PickingStatus.COMPLETED));
        return "picking/completed";
    }

    @PostMapping("/generate")
    public String generatePickingList(@RequestParam Long orderId,
                                      @RequestParam(required = false) Long assignedToUserId,
                                      @RequestParam(required = false) String notes,
                                      RedirectAttributes redirectAttributes) {
        PickingList pl = pickingService.generatePickingList(orderId, assignedToUserId, notes);
        redirectAttributes.addFlashAttribute("success", "Generated picking list " + pl.getPickingCode());
        return "redirect:/picking/" + pl.getId() + "/process";
    }

    @GetMapping("/{id}/assign")
    public String showAssignForm(@PathVariable Long id, Model model) {
        PickingList pl = pickingService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Picking list not found: " + id));
        model.addAttribute("pickingList", pl);
        model.addAttribute("warehouseStaff", userService.findByRole("WAREHOUSE"));
        return "picking/assign";
    }

    @PostMapping("/{id}/assign")
    public String assignPicker(@PathVariable Long id,
                               @RequestParam Long userId,
                               RedirectAttributes redirectAttributes) {
        pickingService.assignPicker(id, userId);
        redirectAttributes.addFlashAttribute("success", "Picker assigned successfully!");
        return "redirect:/picking";
    }

    @GetMapping("/{id}/process")
    public String processPicking(@PathVariable Long id, Model model) {
        PickingList pl = pickingService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Picking list not found: " + id));
        model.addAttribute("pickingList", pl);
        return "picking/process";
    }

    @PostMapping("/{id}/process")
    public String updatePicking(@PathVariable Long id,
                                @RequestParam Map<String, String> allParams,
                                @RequestParam(defaultValue = "false") boolean complete,
                                RedirectAttributes redirectAttributes) {
        Map<Long, Integer> pickedQuantities = new HashMap<>();
        allParams.forEach((key, value) -> {
            if (key.startsWith("qty_")) {
                Long itemId = Long.parseLong(key.substring(4));
                pickedQuantities.put(itemId, Integer.parseInt(value));
            }
        });
        pickingService.updatePickedQuantities(id, pickedQuantities, complete);
        redirectAttributes.addFlashAttribute("success", complete ? "Picking completed!" : "Picking progress saved.");
        return complete ? "redirect:/picking/completed" : "redirect:/picking/" + id + "/process";
    }
}
