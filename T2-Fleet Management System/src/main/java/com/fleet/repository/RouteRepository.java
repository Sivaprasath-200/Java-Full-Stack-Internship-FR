package com.fleet.repository;

import com.fleet.model.Route;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RouteRepository extends JpaRepository<Route, Long> {
    List<Route> findAllByOrderByDistanceAsc();
    List<Route> findAllByOrderByEstimatedTimeAsc();
    List<Route> findByStartLocationContainingIgnoreCaseAndEndLocationContainingIgnoreCase(String startLocation, String endLocation);
}
