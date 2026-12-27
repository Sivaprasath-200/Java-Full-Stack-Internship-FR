package com.supplychain.repository;

import com.supplychain.model.SupplierPerformance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupplierPerformanceRepository extends JpaRepository<SupplierPerformance, Long> {
    Optional<SupplierPerformance> findBySupplierId(Long supplierId);
    List<SupplierPerformance> findAllByOrderByOverallScoreDesc();
}
