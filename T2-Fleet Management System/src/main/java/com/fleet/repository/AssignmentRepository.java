package com.fleet.repository;

import com.fleet.model.DriverAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AssignmentRepository extends JpaRepository<DriverAssignment, Long> {
    List<DriverAssignment> findByDriverId(Long driverId);
    List<DriverAssignment> findByVehicleId(Long vehicleId);
    List<DriverAssignment> findByStatus(String status);
    List<DriverAssignment> findAllByOrderByAssignedDateDesc();
}
