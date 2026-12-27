package com.fulfillment.service;

import com.fulfillment.config.AppConfig;
import com.fulfillment.dto.OrderDto;
import com.fulfillment.model.Order;
import com.fulfillment.model.OrderItem;
import com.fulfillment.repository.OrderRepository;
import com.fulfillment.util.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final AppConfig appConfig;

    public List<Order> findAll() {
        return orderRepository.findAllByOrderByOrderDateDesc();
    }

    public List<Order> findByStatus(OrderStatus status) {
        return orderRepository.findByStatusOrderByOrderDateDesc(status);
    }

    public List<Order> searchOrders(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        return orderRepository.searchOrders(keyword.trim());
    }

    public Optional<Order> findById(Long id) {
        return orderRepository.findById(id);
    }

    public Optional<Order> findByOrderNumber(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber);
    }

    public long countAll() {
        return orderRepository.count();
    }

    public long countByStatus(OrderStatus status) {
        return orderRepository.countByStatus(status);
    }

    @Transactional
    public Order createOrder(OrderDto dto) {
        String orderNumber = dto.getOrderNumber();
        if (orderNumber == null || orderNumber.isBlank()) {
            String suffix = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
            orderNumber = appConfig.getOrderPrefix() + Year.now().getValue() + "-" + suffix;
        }

        Order order = Order.builder()
                .orderNumber(orderNumber)
                .customerName(dto.getCustomerName())
                .customerEmail(dto.getCustomerEmail())
                .customerPhone(dto.getCustomerPhone())
                .shippingAddress(dto.getShippingAddress())
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.PENDING)
                .notes(dto.getNotes())
                .build();

        BigDecimal total = BigDecimal.ZERO;
        if (dto.getItems() != null) {
            for (OrderDto.OrderItemDto itemDto : dto.getItems()) {
                if (itemDto.getProductName() == null || itemDto.getProductName().isBlank()) {
                    continue;
                }
                int qty = itemDto.getQuantity() != null ? itemDto.getQuantity() : 1;
                BigDecimal unitPrice = itemDto.getUnitPrice() != null ? itemDto.getUnitPrice() : BigDecimal.ZERO;
                BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(qty));
                BigDecimal weight = itemDto.getProductWeight() != null ? itemDto.getProductWeight() : BigDecimal.ONE;

                OrderItem item = OrderItem.builder()
                        .productName(itemDto.getProductName())
                        .productSku(itemDto.getProductSku())
                        .quantity(qty)
                        .unitPrice(unitPrice)
                        .totalPrice(lineTotal)
                        .productWeight(weight)
                        .build();
                order.addItem(item);
                total = total.add(lineTotal);
            }
        }
        order.setTotalAmount(total);
        return orderRepository.save(order);
    }

    @Transactional
    public Order updateOrder(Long id, OrderDto dto) {
        Order existing = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));
        existing.setCustomerName(dto.getCustomerName());
        existing.setCustomerEmail(dto.getCustomerEmail());
        existing.setCustomerPhone(dto.getCustomerPhone());
        existing.setShippingAddress(dto.getShippingAddress());
        existing.setNotes(dto.getNotes());
        return orderRepository.save(existing);
    }

    @Transactional
    public Order updateStatus(Long id, OrderStatus status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));
        order.setStatus(status);
        return orderRepository.save(order);
    }

    @Transactional
    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }
}
