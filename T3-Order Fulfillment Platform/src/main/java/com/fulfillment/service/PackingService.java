package com.fulfillment.service;

import com.fulfillment.model.Order;
import com.fulfillment.model.Packing;
import com.fulfillment.model.User;
import com.fulfillment.repository.OrderRepository;
import com.fulfillment.repository.PackingRepository;
import com.fulfillment.repository.UserRepository;
import com.fulfillment.util.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PackingService {

    private final PackingRepository packingRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public List<Packing> findAll() {
        return packingRepository.findAllByOrderByPackingDateDesc();
    }

    public Optional<Packing> findById(Long id) {
        return packingRepository.findById(id);
    }

    public Optional<Packing> findByOrderId(Long orderId) {
        return packingRepository.findByOrderId(orderId);
    }

    @Transactional
    public Packing packOrder(Long orderId, Long packedByUserId, BigDecimal weight,
                             BigDecimal length, BigDecimal width, BigDecimal height,
                             String carrier, String packingSlipNotes) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));

        User packer = packedByUserId != null
                ? userRepository.findById(packedByUserId).orElse(null)
                : null;

        Packing packing = packingRepository.findByOrderId(orderId).orElse(new Packing());
        packing.setOrder(order);
        packing.setPackedBy(packer);
        packing.setPackingDate(LocalDateTime.now());
        packing.setPackageWeight(weight);
        packing.setDimensionsLength(length);
        packing.setDimensionsWidth(width);
        packing.setDimensionsHeight(height);
        packing.setCarrier(carrier);
        packing.setPackingSlip(packingSlipNotes != null && !packingSlipNotes.isBlank()
                ? packingSlipNotes
                : "Packing Slip for " + order.getOrderNumber() + " - Verified & Packed");

        order.setStatus(OrderStatus.PACKED);
        orderRepository.save(order);

        return packingRepository.save(packing);
    }
}
