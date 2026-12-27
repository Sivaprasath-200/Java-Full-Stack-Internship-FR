package com.fleet.service;

import com.fleet.dto.DriverDto;
import com.fleet.model.Driver;
import com.fleet.model.User;
import com.fleet.repository.DriverRepository;
import com.fleet.repository.UserRepository;
import com.fleet.util.DriverStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DriverService {

    private final DriverRepository driverRepository;
    private final UserRepository userRepository;

    public List<Driver> findAll() {
        return driverRepository.findAll();
    }

    public Optional<Driver> findById(Long id) {
        return driverRepository.findById(id);
    }

    public List<Driver> findByStatus(DriverStatus status) {
        return driverRepository.findByStatus(status);
    }

    public long countAll() {
        return driverRepository.count();
    }

    public long countByStatus(DriverStatus status) {
        return driverRepository.countByStatus(status);
    }

    public Driver saveFromDto(DriverDto dto) {
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Driver driver = (dto.getId() != null)
                ? driverRepository.findById(dto.getId()).orElse(new Driver())
                : new Driver();

        driver.setUser(user);
        driver.setLicenseNumber(dto.getLicenseNumber());
        driver.setExperienceYears(dto.getExperienceYears());
        driver.setVehicleType(dto.getVehicleType());
        driver.setStatus(dto.getStatus() != null ? dto.getStatus() : DriverStatus.AVAILABLE);
        driver.setPhone(dto.getPhone() != null && !dto.getPhone().isBlank() ? dto.getPhone() : user.getPhone());

        return driverRepository.save(driver);
    }

    public Driver save(Driver driver) {
        return driverRepository.save(driver);
    }

    public void deleteById(Long id) {
        driverRepository.deleteById(id);
    }
}
