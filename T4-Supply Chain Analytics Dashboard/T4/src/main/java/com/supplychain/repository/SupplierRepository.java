package com.supplychain.repository;

import com.supplychain.model.Supplier;
import com.supplychain.util.SupplierStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    List<Supplier> findByStatus(SupplierStatus status);
    List<Supplier> findByNameContainingIgnoreCase(String name);
    long countByStatus(SupplierStatus status);
}
