package com.fulfillment.repository;

import com.fulfillment.model.Shipment;
import com.fulfillment.util.ShippingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShipmentRepository extends JpaRepository<Shipment, Long> {
    Optional<Shipment> findByTrackingNumber(String trackingNumber);
    Optional<Shipment> findByOrderId(Long orderId);
    List<Shipment> findByStatusOrderByShippingDateDesc(ShippingStatus status);
    List<Shipment> findAllByOrderByShippingDateDesc();
    long countByStatus(ShippingStatus status);
}
