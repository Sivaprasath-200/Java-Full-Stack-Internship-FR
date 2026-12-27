package com.fulfillment.controller;

import com.fulfillment.dto.TrackingDto;
import com.fulfillment.model.Shipment;
import com.fulfillment.service.ShippingService;
import com.fulfillment.service.TrackingService;
import com.fulfillment.util.TrackingStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/tracking")
@RequiredArgsConstructor
public class TrackingController {

    private final TrackingService trackingService;
    private final ShippingService shippingService;

    @GetMapping
    public String listTracking(Model model) {
        model.addAttribute("shipments", shippingService.findAll());
        return "tracking/list";
    }

    @GetMapping("/{shipmentId}")
    public String trackingDetail(@PathVariable Long shipmentId, Model model) {
        Shipment shipment = shippingService.findById(shipmentId)
                .orElseThrow(() -> new IllegalArgumentException("Shipment not found: " + shipmentId));
        model.addAttribute("shipment", shipment);
        model.addAttribute("events", trackingService.getTrackingHistory(shipmentId));
        return "tracking/detail";
    }

    @GetMapping("/{shipmentId}/update")
    public String showUpdateForm(@PathVariable Long shipmentId, Model model) {
        Shipment shipment = shippingService.findById(shipmentId)
                .orElseThrow(() -> new IllegalArgumentException("Shipment not found: " + shipmentId));
        TrackingDto dto = new TrackingDto();
        dto.setShipmentId(shipmentId);
        model.addAttribute("shipment", shipment);
        model.addAttribute("trackingDto", dto);
        model.addAttribute("trackingStatuses", TrackingStatus.values());
        return "tracking/update";
    }

    @PostMapping("/update")
    public String addTrackingEvent(@Valid @ModelAttribute("trackingDto") TrackingDto dto,
                                   BindingResult result,
                                   RedirectAttributes redirectAttributes,
                                   Model model) {
        if (result.hasErrors()) {
            model.addAttribute("shipment", shippingService.findById(dto.getShipmentId()).orElse(null));
            model.addAttribute("trackingStatuses", TrackingStatus.values());
            return "tracking/update";
        }
        trackingService.addTrackingEvent(dto);
        redirectAttributes.addFlashAttribute("success", "Tracking event added!");
        return "redirect:/tracking/" + dto.getShipmentId();
    }
}
