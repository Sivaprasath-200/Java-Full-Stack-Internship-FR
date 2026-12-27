package com.fleet.service;

import com.fleet.model.Driver;
import com.fleet.model.DriverAssignment;
import com.fleet.model.Vehicle;
import com.fleet.repository.AssignmentRepository;
import com.fleet.repository.DriverRepository;
import com.fleet.repository.VehicleRepository;
import com.fleet.util.DriverStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final DriverRepository driverRepository;
    private final VehicleRepository vehicleRepository;

    public List<DriverAssignment> findAll() {
        return assignmentRepository.findAllByOrderByAssignedDateDesc();
    }

    public List<DriverAssignment> findByDriverId(Long driverId) {
        return assignmentRepository.findByDriverId(driverId);
    }

    public List<DriverAssignment> findByVehicleId(Long vehicleId) {
        return assignmentRepository.findByVehicleId(vehicleId);
    }

    @Transactional
    public DriverAssignment assignDriver(Long driverId, Long vehicleId, LocalDate assignedDate, String notes) {
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new IllegalArgumentException("Driver not found"));
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found"));

        DriverAssignment assignment = new DriverAssignment();
        assignment.setDriver(driver);
        assignment.setVehicle(vehicle);
        assignment.setAssignedDate(assignedDate != null ? assignedDate : LocalDate.now());
        assignment.setStatus("ACTIVE");
        assignment.setNotes(notes);

        driver.setStatus(DriverStatus.ON_DUTY);
        driverRepository.save(driver);

        return assignmentRepository.save(assignment);
    }

    @Transactional
    public void completeAssignment(Long assignmentId) {
        DriverAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assignment not found"));
        assignment.setStatus("COMPLETED");
        assignmentRepository.save(assignment);

        Driver driver = assignment.getDriver();
        driver.setStatus(DriverStatus.AVAILABLE);
        driverRepository.save(driver);
    }
}
