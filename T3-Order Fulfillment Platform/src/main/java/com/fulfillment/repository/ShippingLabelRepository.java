package com.fulfillment.repository;

import com.fulfillment.model.ShippingLabel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ShippingLabelRepository extends JpaRepository<ShippingLabel, Long> {
    Optional<ShippingLabel> findByShipmentId(Long shipmentId);
}
