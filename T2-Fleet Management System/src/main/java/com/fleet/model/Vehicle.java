package com.fleet.model;

import com.fleet.util.VehicleStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Entity
@Table(name = "vehicles")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "registration_number", nullable = false, unique = true, length = 30)
    private String registrationNumber;

    @Column(nullable = false, length = 80)
    private String model;

    @Column(nullable = false, length = 80)
    private String make;

    @Column(nullable = false)
    private Integer year;

    @Column(name = "fuel_type", nullable = false, length = 30)
    private String fuelType; // DIESEL, PETROL, ELECTRIC, HYBRID, CNG

    @Column(nullable = false)
    private Double mileage = 0.0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private VehicleStatus status = VehicleStatus.ACTIVE;

    @Column(nullable = false)
    private Integer capacity;

    @Column(name = "purchase_date")
    private LocalDate purchaseDate;
}
