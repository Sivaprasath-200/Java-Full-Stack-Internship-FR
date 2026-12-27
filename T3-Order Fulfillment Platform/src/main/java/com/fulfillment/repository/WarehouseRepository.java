package com.fulfillment.repository;

import com.fulfillment.model.WarehouseLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WarehouseRepository extends JpaRepository<WarehouseLocation, Long> {
    List<WarehouseLocation> findByZone(String zone);
    Optional<WarehouseLocation> findFirstByProductSku(String productSku);
    List<WarehouseLocation> findByProductSku(String productSku);
}
