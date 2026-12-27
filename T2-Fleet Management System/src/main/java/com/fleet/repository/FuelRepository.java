package com.fleet.repository;

import com.fleet.model.FuelRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FuelRepository extends JpaRepository<FuelRecord, Long> {
    List<FuelRecord> findByVehicleId(Long vehicleId);
    List<FuelRecord> findByDriverId(Long driverId);
    List<FuelRecord> findAllByOrderByFuelDateDesc();

    @Query("SELECT COALESCE(SUM(f.fuelAmount), 0.0) FROM FuelRecord f")
    Double getTotalFuelUsed();

    @Query("SELECT COALESCE(SUM(f.cost), 0.0) FROM FuelRecord f")
    Double getTotalFuelCost();
}
