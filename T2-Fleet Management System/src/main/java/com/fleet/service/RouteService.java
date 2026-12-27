package com.fleet.service;

import com.fleet.model.Route;
import com.fleet.repository.RouteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RouteService {

    private final RouteRepository routeRepository;

    public List<Route> findAll() {
        return routeRepository.findAll();
    }

    public Optional<Route> findById(Long id) {
        return routeRepository.findById(id);
    }

    public Route save(Route route) {
        return routeRepository.save(route);
    }

    public List<Route> getOptimizedRoutes(String start, String end, String criteria) {
        List<Route> candidates;
        if (start != null && !start.isBlank() && end != null && !end.isBlank()) {
            candidates = routeRepository.findByStartLocationContainingIgnoreCaseAndEndLocationContainingIgnoreCase(
                    start.trim(), end.trim());
        } else {
            candidates = routeRepository.findAll();
        }

        if ("time".equalsIgnoreCase(criteria)) {
            return candidates.stream()
                    .sorted(Comparator.comparingInt(Route::getEstimatedTime))
                    .toList();
        }
        return candidates.stream()
                .sorted(Comparator.comparingDouble(Route::getDistance))
                .toList();
    }
}
