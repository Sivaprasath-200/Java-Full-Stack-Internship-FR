package com.fulfillment.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

@Entity
@Table(name = "shipping_labels")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShippingLabel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_id", nullable = false, unique = true)
    @ToString.Exclude
    private Shipment shipment;

    @Column(name = "label_url", nullable = false, length = 500)
    private String labelUrl;

    @Column(name = "label_format", nullable = false, length = 20)
    @Builder.Default
    private String labelFormat = "PDF";

    @Column(name = "generated_at", nullable = false)
    private LocalDateTime generatedAt;

    @PrePersist
    protected void onCreate() {
        if (this.generatedAt == null) {
            this.generatedAt = LocalDateTime.now();
        }
    }
}
