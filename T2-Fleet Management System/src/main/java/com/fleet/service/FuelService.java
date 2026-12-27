package com.fleet.service;

import com.fleet.model.Driver;
import com.fleet.model.FuelRecord;
import com.fleet.model.Vehicle;
import com.fleet.repository.DriverRepository;
import com.fleet.repository.FuelRepository;
import com.fleet.repository.VehicleRepository;
import com.fleet.util.FuelUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FuelService {

    private final FuelRepository fuelRepository;
    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;

    public List<FuelRecord> findAll() {
        return fuelRepository.findAllByOrderByFuelDateDesc();
    }

    public List<FuelRecord> findByVehicleId(Long vehicleId) {
        return fuelRepository.findByVehicleId(vehicleId);
    }

    public Double getTotalFuelUsed() {
        Double val = fuelRepository.getTotalFuelUsed();
        return val != null ? Math.round(val * 100.0) / 100.0 : 0.0;
    }

    public Double getTotalFuelCost() {
        Double val = fuelRepository.getTotalFuelCost();
        return val != null ? Math.round(val * 100.0) / 100.0 : 0.0;
    }

    public double getVehicleFuelEfficiency(Long vehicleId) {
        return FuelUtils.calculateFuelEfficiency(fuelRepository.findByVehicleId(vehicleId));
    }

    public FuelRecord logFuel(Long vehicleId, Long driverId, LocalDate fuelDate, Double fuelAmount,
                              Double cost, String fuelType, Double odometerReading) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found"));
        Driver driver = (driverId != null)
                ? driverRepository.findById(driverId).orElse(null)
                : null;

        FuelRecord record = new FuelRecord();
        record.setVehicle(vehicle);
        record.setDriver(driver);
        record.setFuelDate(fuelDate != null ? fuelDate : LocalDate.now());
        record.setFuelAmount(fuelAmount);
        record.setCost(cost);
        record.setFuelType(fuelType != null && !fuelType.isBlank() ? fuelType : vehicle.getFuelType());
        record.setOdometerReading(odometerReading);

        if (odometerReading != null && odometerReading > vehicle.getMileage()) {
            vehicle.setMileage(odometerReading);
            vehicleRepository.save(vehicle);
        }

        return fuelRepository.save(record);
    }
}
