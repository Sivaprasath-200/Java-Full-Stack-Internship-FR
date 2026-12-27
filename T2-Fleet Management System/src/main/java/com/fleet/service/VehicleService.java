package com.fleet.service;

import com.fleet.dto.VehicleDto;
import com.fleet.model.Vehicle;
import com.fleet.repository.VehicleRepository;
import com.fleet.util.VehicleStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    public List<Vehicle> findAll() {
        return vehicleRepository.findAll();
    }

    public List<Vehicle> search(String keyword, VehicleStatus status) {
        String kw = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
        return vehicleRepository.searchVehicles(kw, status);
    }

    public Optional<Vehicle> findById(Long id) {
        return vehicleRepository.findById(id);
    }

    public List<Vehicle> findByStatus(VehicleStatus status) {
        return vehicleRepository.findByStatus(status);
    }

    public long countAll() {
        return vehicleRepository.count();
    }

    public long countByStatus(VehicleStatus status) {
        return vehicleRepository.countByStatus(status);
    }

    public Vehicle saveFromDto(VehicleDto dto) {
        Vehicle vehicle = (dto.getId() != null)
                ? vehicleRepository.findById(dto.getId()).orElse(new Vehicle())
                : new Vehicle();

        vehicle.setRegistrationNumber(dto.getRegistrationNumber());
        vehicle.setMake(dto.getMake());
        vehicle.setModel(dto.getModel());
        vehicle.setYear(dto.getYear());
        vehicle.setFuelType(dto.getFuelType());
        vehicle.setMileage(dto.getMileage());
        vehicle.setStatus(dto.getStatus() != null ? dto.getStatus() : VehicleStatus.ACTIVE);
        vehicle.setCapacity(dto.getCapacity());
        vehicle.setPurchaseDate(dto.getPurchaseDate());

        return vehicleRepository.save(vehicle);
    }

    public Vehicle save(Vehicle vehicle) {
        return vehicleRepository.save(vehicle);
    }

    public void deleteById(Long id) {
        vehicleRepository.deleteById(id);
    }
}
