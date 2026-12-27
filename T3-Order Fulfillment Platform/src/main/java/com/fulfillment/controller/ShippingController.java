package com.fulfillment.controller;

import com.fulfillment.dto.ShippingDto;
import com.fulfillment.model.Shipment;
import com.fulfillment.repository.CarrierRepository;
import com.fulfillment.service.LabelService;
import com.fulfillment.service.OrderService;
import com.fulfillment.service.ShippingService;
import com.fulfillment.util.BarcodeUtils;
import com.fulfillment.util.OrderStatus;
import com.fulfillment.util.ShippingStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/shipping")
@RequiredArgsConstructor
public class ShippingController {

    private final ShippingService shippingService;
    private final OrderService orderService;
    private final LabelService labelService;
    private final CarrierRepository carrierRepository;

    @GetMapping
    public String listShipments(Model model) {
        model.addAttribute("shipments", shippingService.findAll());
        model.addAttribute("packedOrders", orderService.findByStatus(OrderStatus.PACKED));
        return "shipping/list";
    }

    @GetMapping("/create")
    public String showCreateShipment(@RequestParam(required = false) Long orderId, Model model) {
        ShippingDto dto = new ShippingDto();
        dto.setOrderId(orderId);
        model.addAttribute("shippingDto", dto);
        model.addAttribute("packedOrders", orderService.findByStatus(OrderStatus.PACKED));
        model.addAttribute("carriers", carrierRepository.findByIsActiveTrue());
        return "shipping/create";
    }

    @PostMapping("/create")
    public String createShipment(@Valid @ModelAttribute("shippingDto") ShippingDto dto,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes,
                                 Model model) {
        if (result.hasErrors()) {
            model.addAttribute("packedOrders", orderService.findByStatus(OrderStatus.PACKED));
            model.addAttribute("carriers", carrierRepository.findByIsActiveTrue());
            return "shipping/create";
        }
        Shipment shipment = shippingService.createShipment(dto);
        redirectAttributes.addFlashAttribute("success", "Shipment created! Tracking #: " + shipment.getTrackingNumber());
        return "redirect:/shipping/" + shipment.getId();
    }

    @GetMapping("/{id}")
    public String shipmentDetail(@PathVariable Long id, Model model) {
        Shipment shipment = shippingService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Shipment not found: " + id));
        model.addAttribute("shipment", shipment);
        model.addAttribute("statuses", ShippingStatus.values());
        model.addAttribute("barcodeBase64", BarcodeUtils.generateBarcodeBase64(shipment.getTrackingNumber(), 300, 70));
        return "shipping/detail";
    }

    @GetMapping("/{id}/label")
    public String viewLabel(@PathVariable Long id, Model model) {
        Shipment shipment = shippingService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Shipment not found: " + id));
        model.addAttribute("shipment", shipment);
        model.addAttribute("barcodeBase64", BarcodeUtils.generateBarcodeBase64(shipment.getTrackingNumber(), 320, 80));
        return "shipping/label";
    }

    @GetMapping("/{id}/label/pdf")
    public ResponseEntity<byte[]> downloadLabelPdf(@PathVariable Long id) {
        Shipment shipment = shippingService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Shipment not found: " + id));
        byte[] pdfBytes = labelService.generateShippingLabelPdf(shipment);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=label-" + shipment.getTrackingNumber() + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam ShippingStatus status,
                               RedirectAttributes redirectAttributes) {
        shippingService.updateStatus(id, status);
        redirectAttributes.addFlashAttribute("success", "Shipment status updated!");
        return "redirect:/shipping/" + id;
    }
}
