package com.fulfillment.repository;

import com.fulfillment.model.DeliveryTracking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrackingRepository extends JpaRepository<DeliveryTracking, Long> {
    List<DeliveryTracking> findByShipmentIdOrderByTimestampDesc(Long shipmentId);
}
