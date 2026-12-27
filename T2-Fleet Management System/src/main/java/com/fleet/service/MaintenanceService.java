package com.fleet.service;

import com.fleet.dto.MaintenanceDto;
import com.fleet.model.InsuranceRecord;
import com.fleet.model.MaintenanceRecord;
import com.fleet.model.MaintenanceReminder;
import com.fleet.model.Vehicle;
import com.fleet.repository.InsuranceRepository;
import com.fleet.repository.MaintenanceReminderRepository;
import com.fleet.repository.MaintenanceRepository;
import com.fleet.repository.VehicleRepository;
import com.fleet.util.VehicleStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MaintenanceService {

    private final MaintenanceRepository maintenanceRepository;
    private final VehicleRepository vehicleRepository;
    private final InsuranceRepository insuranceRepository;
    private final MaintenanceReminderRepository reminderRepository;

    public List<MaintenanceRecord> findAll() {
        return maintenanceRepository.findAllByOrderByScheduledDateDesc();
    }

    public Optional<MaintenanceRecord> findById(Long id) {
        return maintenanceRepository.findById(id);
    }

    public List<MaintenanceRecord> findByVehicleId(Long vehicleId) {
        return maintenanceRepository.findByVehicleId(vehicleId);
    }

    public long countPending() {
        return maintenanceRepository.countByStatus("SCHEDULED") + maintenanceRepository.countByStatus("IN_PROGRESS");
    }

    public Double getTotalMaintenanceCost() {
        Double cost = maintenanceRepository.getTotalMaintenanceCost();
        return cost != null ? cost : 0.0;
    }

    @Transactional
    public MaintenanceRecord saveFromDto(MaintenanceDto dto) {
        Vehicle vehicle = vehicleRepository.findById(dto.getVehicleId())
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found"));

        MaintenanceRecord record = (dto.getId() != null)
                ? maintenanceRepository.findById(dto.getId()).orElse(new MaintenanceRecord())
                : new MaintenanceRecord();

        record.setVehicle(vehicle);
        record.setMaintenanceType(dto.getMaintenanceType());
        record.setDescription(dto.getDescription());
        record.setScheduledDate(dto.getScheduledDate());
        record.setCompletedDate(dto.getCompletedDate());
        record.setCost(dto.getCost() != null ? dto.getCost() : 0.0);
        String status = dto.getStatus() != null ? dto.getStatus() : "SCHEDULED";
        record.setStatus(status);

        if ("IN_PROGRESS".equals(status)) {
            vehicle.setStatus(VehicleStatus.MAINTENANCE);
            vehicleRepository.save(vehicle);
        } else if ("COMPLETED".equals(status)) {
            if (record.getCompletedDate() == null) {
                record.setCompletedDate(LocalDate.now());
            }
            vehicle.setStatus(VehicleStatus.ACTIVE);
            vehicleRepository.save(vehicle);
        }

        return maintenanceRepository.save(record);
    }

    @Transactional
    public void updateStatus(Long id, String status) {
        MaintenanceRecord record = maintenanceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Maintenance record not found"));
        record.setStatus(status);
        if ("COMPLETED".equals(status)) {
            record.setCompletedDate(LocalDate.now());
            record.getVehicle().setStatus(VehicleStatus.ACTIVE);
            vehicleRepository.save(record.getVehicle());
        } else if ("IN_PROGRESS".equals(status)) {
            record.getVehicle().setStatus(VehicleStatus.MAINTENANCE);
            vehicleRepository.save(record.getVehicle());
        }
        maintenanceRepository.save(record);
    }

    public List<InsuranceRecord> findAllInsurance() {
        return insuranceRepository.findAll();
    }

    public List<InsuranceRecord> findInsuranceByVehicle(Long vehicleId) {
        return insuranceRepository.findByVehicleId(vehicleId);
    }

    public List<MaintenanceReminder> findPendingReminders() {
        return reminderRepository.findByIsSentFalseOrderByReminderDateAsc();
    }
}
