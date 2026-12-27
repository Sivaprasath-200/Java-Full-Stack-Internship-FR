package com.supplychain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "shipments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Shipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @NotBlank(message = "Tracking number is required")
    @Column(name = "tracking_number", nullable = false, unique = true, length = 80)
    private String trackingNumber;

    @Column(nullable = false, length = 80)
    private String carrier;

    @Column(name = "shipment_date", nullable = false)
    private LocalDate shipmentDate;

    @Column(nullable = false, length = 40)
    private String status = "IN_TRANSIT";

    @Column(length = 150)
    private String location;

    @OneToMany(mappedBy = "shipment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Delivery> deliveries = new ArrayList<>();
}
