package com.supplychain.repository;

import com.supplychain.model.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    List<Delivery> findByShipmentId(Long shipmentId);
    List<Delivery> findByStatus(String status);
}
