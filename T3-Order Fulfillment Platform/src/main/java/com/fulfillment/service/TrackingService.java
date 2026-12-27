package com.fulfillment.service;

import com.fulfillment.dto.TrackingDto;
import com.fulfillment.model.DeliveryTracking;
import com.fulfillment.model.Shipment;
import com.fulfillment.repository.OrderRepository;
import com.fulfillment.repository.ShipmentRepository;
import com.fulfillment.repository.TrackingRepository;
import com.fulfillment.util.OrderStatus;
import com.fulfillment.util.ShippingStatus;
import com.fulfillment.util.TrackingStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TrackingService {

    private final TrackingRepository trackingRepository;
    private final ShipmentRepository shipmentRepository;
    private final OrderRepository orderRepository;

    public List<DeliveryTracking> getTrackingHistory(Long shipmentId) {
        return trackingRepository.findByShipmentIdOrderByTimestampDesc(shipmentId);
    }

    @Transactional
    public DeliveryTracking addTrackingEvent(TrackingDto dto) {
        Shipment shipment = shipmentRepository.findById(dto.getShipmentId())
                .orElseThrow(() -> new IllegalArgumentException("Shipment not found: " + dto.getShipmentId()));

        DeliveryTracking event = DeliveryTracking.builder()
                .shipment(shipment)
                .status(dto.getStatus())
                .location(dto.getLocation())
                .latitude(dto.getLatitude())
                .longitude(dto.getLongitude())
                .timestamp(LocalDateTime.now())
                .description(dto.getDescription())
                .build();

        if (dto.getStatus() == TrackingStatus.DELIVERED) {
            shipment.setStatus(ShippingStatus.DELIVERED);
            shipment.setActualDelivery(LocalDateTime.now());
            shipment.getOrder().setStatus(OrderStatus.DELIVERED);
            orderRepository.save(shipment.getOrder());
        } else if (dto.getStatus() == TrackingStatus.IN_TRANSIT ||
                   dto.getStatus() == TrackingStatus.PICKED_UP ||
                   dto.getStatus() == TrackingStatus.OUT_FOR_DELIVERY) {
            shipment.setStatus(ShippingStatus.IN_TRANSIT);
            shipment.getOrder().setStatus(OrderStatus.IN_TRANSIT);
            orderRepository.save(shipment.getOrder());
        }
        shipmentRepository.save(shipment);

        return trackingRepository.save(event);
    }
}
