package com.fulfillment.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "packing")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Packing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    @ToString.Exclude
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "packed_by")
    @ToString.Exclude
    private User packedBy;

    @Column(name = "packing_date", nullable = false)
    private LocalDateTime packingDate;

    @Column(name = "package_weight", nullable = false, precision = 8, scale = 2)
    private BigDecimal packageWeight;

    @Column(name = "dimensions_length", precision = 8, scale = 2)
    private BigDecimal dimensionsLength;

    @Column(name = "dimensions_width", precision = 8, scale = 2)
    private BigDecimal dimensionsWidth;

    @Column(name = "dimensions_height", precision = 8, scale = 2)
    private BigDecimal dimensionsHeight;

    @Column(name = "packing_slip", columnDefinition = "TEXT")
    private String packingSlip;

    @Column(length = 60)
    private String carrier;

    @PrePersist
    protected void onCreate() {
        if (this.packingDate == null) {
            this.packingDate = LocalDateTime.now();
        }
    }
}
