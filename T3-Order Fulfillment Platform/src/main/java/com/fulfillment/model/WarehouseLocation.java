package com.fulfillment.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "warehouse_locations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WarehouseLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Zone is required")
    @Column(nullable = false, length = 60)
    private String zone;

    @NotBlank(message = "Aisle is required")
    @Column(nullable = false, length = 30)
    private String aisle;

    @NotBlank(message = "Shelf is required")
    @Column(nullable = false, length = 30)
    private String shelf;

    @NotBlank(message = "Bin is required")
    @Column(nullable = false, length = 30)
    private String bin;

    @Column(name = "product_sku", length = 60)
    private String productSku;

    @Column(nullable = false)
    @Builder.Default
    private Integer quantity = 0;

    @Column(name = "max_capacity", nullable = false)
    @Builder.Default
    private Integer maxCapacity = 100;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        this.lastUpdated = LocalDateTime.now();
    }

    public String getFormattedLocation() {
        return String.format("%s | Aisle %s, Shelf %s, Bin %s", zone, aisle, shelf, bin);
    }
}
