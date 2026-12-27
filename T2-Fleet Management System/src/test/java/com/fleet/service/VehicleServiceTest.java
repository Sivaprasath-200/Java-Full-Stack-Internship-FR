package com.fleet.service;

import com.fleet.dto.VehicleDto;
import com.fleet.model.Vehicle;
import com.fleet.repository.VehicleRepository;
import com.fleet.util.FuelUtils;
import com.fleet.util.VehicleStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @InjectMocks
    private VehicleService vehicleService;

    @Test
    void saveFromDto_createsVehicle() {
        VehicleDto dto = new VehicleDto();
        dto.setRegistrationNumber("KA-01-AB-1234");
        dto.setMake("Toyota");
        dto.setModel("Land Cruiser");
        dto.setYear(2022);
        dto.setFuelType("DIESEL");
        dto.setMileage(42500.0);
        dto.setCapacity(7);
        dto.setStatus(VehicleStatus.ACTIVE);

        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(inv -> inv.getArgument(0));

        Vehicle saved = vehicleService.saveFromDto(dto);
        assertEquals("KA-01-AB-1234", saved.getRegistrationNumber());
        assertEquals(VehicleStatus.ACTIVE, saved.getStatus());
        verify(vehicleRepository, times(1)).save(any(Vehicle.class));
    }

    @Test
    void estimateRouteFuelCost_calculatesCorrectly() {
        double cost = FuelUtils.estimateRouteFuelCost(100.0, 10.0, 1.25);
        assertEquals(12.50, cost);
    }

    @Test
    void findAll_returnsList() {
        when(vehicleRepository.findAll()).thenReturn(List.of(new Vehicle()));
        assertEquals(1, vehicleService.findAll().size());
    }
}
