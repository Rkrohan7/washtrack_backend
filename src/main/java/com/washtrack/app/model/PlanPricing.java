package com.washtrack.app.model;

import com.washtrack.app.common.BaseEntity;
import com.washtrack.app.common.enums.VehicleType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "plan_pricing",
        uniqueConstraints = @UniqueConstraint(name = "uk_plan_society_vehicle",
                columnNames = {"plan_id", "society_id", "vehicle_type"}),
        indexes = {
                @Index(name = "idx_plan_pricing_plan", columnList = "plan_id"),
                @Index(name = "idx_plan_pricing_society", columnList = "society_id")
        })
public class PlanPricing extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    private Plan plan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "society_id", nullable = false)
    private Society society;

    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_type", nullable = false, length = 16)
    private VehicleType vehicleType;

    @Column(nullable = false)
    private Integer price;
}
