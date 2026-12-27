package com.supplychain.service;

import com.supplychain.model.Delivery;
import com.supplychain.model.Order;
import com.supplychain.model.Shipment;
import com.supplychain.repository.DeliveryRepository;
import com.supplychain.repository.OrderRepository;
import com.supplychain.repository.ShipmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ShipmentRepository shipmentRepository;
    private final DeliveryRepository deliveryRepository;

    public List<Order> findAllOrders() {
        return orderRepository.findAll();
    }

    public Optional<Order> findOrderById(Long id) {
        return orderRepository.findById(id);
    }

    @Transactional
    public Order saveOrder(Order order) {
        return orderRepository.save(order);
    }

    public List<Shipment> findShipmentsByOrderId(Long orderId) {
        return shipmentRepository.findByOrderId(orderId);
    }

    public List<Shipment> findAllShipments() {
        return shipmentRepository.findAll();
    }

    public long countOrdersInTransit() {
        return shipmentRepository.countByStatus("IN_TRANSIT");
    }

    public List<Delivery> findAllDeliveries() {
        return deliveryRepository.findAll();
    }

    public List<Delivery> findDeliveriesByShipmentId(Long shipmentId) {
        return deliveryRepository.findByShipmentId(shipmentId);
    }
}
