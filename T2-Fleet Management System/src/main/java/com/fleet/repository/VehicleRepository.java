package com.fleet.repository;

import com.fleet.model.Vehicle;
import com.fleet.util.VehicleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    Optional<Vehicle> findByRegistrationNumber(String registrationNumber);
    boolean existsByRegistrationNumber(String registrationNumber);
    List<Vehicle> findByStatus(VehicleStatus status);
    long countByStatus(VehicleStatus status);

    @Query("SELECT v FROM Vehicle v WHERE " +
           "(:keyword IS NULL OR LOWER(v.registrationNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(v.make) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(v.model) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:status IS NULL OR v.status = :status)")
    List<Vehicle> searchVehicles(@Param("keyword") String keyword, @Param("status") VehicleStatus status);
}
