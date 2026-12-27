package com.fleet.repository;

import com.fleet.model.MaintenanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MaintenanceRepository extends JpaRepository<MaintenanceRecord, Long> {
    List<MaintenanceRecord> findByVehicleId(Long vehicleId);
    List<MaintenanceRecord> findByStatus(String status);
    long countByStatus(String status);
    List<MaintenanceRecord> findAllByOrderByScheduledDateDesc();

    @Query("SELECT COALESCE(SUM(m.cost), 0.0) FROM MaintenanceRecord m")
    Double getTotalMaintenanceCost();
}
