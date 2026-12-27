package com.fulfillment.service;

import com.fulfillment.config.AppConfig;
import com.fulfillment.dto.ShippingDto;
import com.fulfillment.model.*;
import com.fulfillment.repository.*;
import com.fulfillment.util.OrderStatus;
import com.fulfillment.util.ShippingStatus;
import com.fulfillment.util.TrackingStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShippingService {

    private final ShipmentRepository shipmentRepository;
    private final OrderRepository orderRepository;
    private final PackingRepository packingRepository;
    private final ShippingLabelRepository shippingLabelRepository;
    private final TrackingRepository trackingRepository;
    private final AppConfig appConfig;

    public List<Shipment> findAll() {
        return shipmentRepository.findAllByOrderByShippingDateDesc();
    }

    public List<Shipment> findByStatus(ShippingStatus status) {
        return shipmentRepository.findByStatusOrderByShippingDateDesc(status);
    }

    public Optional<Shipment> findById(Long id) {
        return shipmentRepository.findById(id);
    }

    public Optional<Shipment> findByTrackingNumber(String trackingNumber) {
        return shipmentRepository.findByTrackingNumber(trackingNumber);
    }

    public long countByStatus(ShippingStatus status) {
        return shipmentRepository.countByStatus(status);
    }

    @Transactional
    public Shipment createShipment(ShippingDto dto) {
        Order order = orderRepository.findById(dto.getOrderId())
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + dto.getOrderId()));

        Packing packing = dto.getPackingId() != null
                ? packingRepository.findById(dto.getPackingId()).orElse(null)
                : packingRepository.findByOrderId(order.getId()).orElse(null);

        String trackingNumber = appConfig.getShippingPrefix()
                + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();

        Shipment shipment = Shipment.builder()
                .order(order)
                .packing(packing)
                .carrier(dto.getCarrier() != null ? dto.getCarrier() : appConfig.getDefaultCarrier())
                .trackingNumber(trackingNumber)
                .shippingDate(LocalDateTime.now())
                .estimatedDelivery(dto.getEstimatedDelivery() != null ? dto.getEstimatedDelivery() : LocalDate.now().plusDays(3))
                .status(ShippingStatus.LABEL_CREATED)
                .shippingCost(dto.getShippingCost() != null ? dto.getShippingCost() : new BigDecimal("12.50"))
                .build();

        Shipment saved = shipmentRepository.save(shipment);

        ShippingLabel label = ShippingLabel.builder()
                .shipment(saved)
                .labelUrl("/shipping/" + saved.getId() + "/label/pdf")
                .labelFormat("PDF")
                .generatedAt(LocalDateTime.now())
                .build();
        shippingLabelRepository.save(label);

        DeliveryTracking initialEvent = DeliveryTracking.builder()
                .shipment(saved)
                .status(TrackingStatus.LABEL_CREATED)
                .location("Fulfillment Center - Dispatch Dock")
                .timestamp(LocalDateTime.now())
                .description("Shipping label created for " + saved.getCarrier() + " (" + trackingNumber + ")")
                .build();
        trackingRepository.save(initialEvent);

        order.setStatus(OrderStatus.SHIPPED);
        orderRepository.save(order);

        return saved;
    }

    @Transactional
    public Shipment updateStatus(Long shipmentId, ShippingStatus status) {
        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new IllegalArgumentException("Shipment not found: " + shipmentId));
        shipment.setStatus(status);
        if (status == ShippingStatus.DELIVERED) {
            shipment.setActualDelivery(LocalDateTime.now());
            shipment.getOrder().setStatus(OrderStatus.DELIVERED);
            orderRepository.save(shipment.getOrder());
        } else if (status == ShippingStatus.IN_TRANSIT) {
            shipment.getOrder().setStatus(OrderStatus.IN_TRANSIT);
            orderRepository.save(shipment.getOrder());
        }
        return shipmentRepository.save(shipment);
    }
}
