package com.fleet.service;

import com.fleet.dto.TripDto;
import com.fleet.model.Driver;
import com.fleet.model.Route;
import com.fleet.model.Trip;
import com.fleet.model.Vehicle;
import com.fleet.repository.DriverRepository;
import com.fleet.repository.RouteRepository;
import com.fleet.repository.TripRepository;
import com.fleet.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TripService {

    private final TripRepository tripRepository;
    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final RouteRepository routeRepository;

    public List<Trip> findAll() {
        return tripRepository.findAllByOrderByTripDateDesc();
    }

    public Optional<Trip> findById(Long id) {
        return tripRepository.findById(id);
    }

    public Trip saveFromDto(TripDto dto) {
        Vehicle vehicle = vehicleRepository.findById(dto.getVehicleId())
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found"));
        Driver driver = driverRepository.findById(dto.getDriverId())
                .orElseThrow(() -> new IllegalArgumentException("Driver not found"));
        Route route = routeRepository.findById(dto.getRouteId())
                .orElseThrow(() -> new IllegalArgumentException("Route not found"));

        Trip trip = (dto.getId() != null)
                ? tripRepository.findById(dto.getId()).orElse(new Trip())
                : new Trip();

        trip.setVehicle(vehicle);
        trip.setDriver(driver);
        trip.setRoute(route);
        trip.setTripDate(dto.getTripDate());
        trip.setStartTime(dto.getStartTime());
        trip.setEndTime(dto.getEndTime());
        trip.setDistanceTraveled(dto.getDistanceTraveled() != null ? dto.getDistanceTraveled() : route.getDistance());
        trip.setStatus(dto.getStatus() != null ? dto.getStatus() : "PLANNED");

        return tripRepository.save(trip);
    }

    public void updateStatus(Long id, String status) {
        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Trip not found"));
        trip.setStatus(status);
        tripRepository.save(trip);
    }
}
