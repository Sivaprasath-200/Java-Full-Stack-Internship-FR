package com.fleet.repository;

import com.fleet.model.InsuranceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface InsuranceRepository extends JpaRepository<InsuranceRecord, Long> {
    List<InsuranceRecord> findByVehicleId(Long vehicleId);
}
