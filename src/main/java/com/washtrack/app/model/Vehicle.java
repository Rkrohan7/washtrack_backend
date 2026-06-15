package com.washtrack.app.model;

import com.washtrack.app.common.BaseEntity;
import com.washtrack.app.common.enums.Status;
import com.washtrack.app.common.enums.VehicleType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "vehicles",
        indexes = {
                @Index(name = "idx_vehicle_company", columnList = "company_id"),
                @Index(name = "idx_vehicle_customer", columnList = "customer_id"),
                @Index(name = "idx_vehicle_society", columnList = "society_id"),
                @Index(name = "idx_vehicle_reg", columnList = "reg_number")
        })
public class Vehicle extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "society_id", nullable = false)
    private Society society;

    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_type", length = 16)
    private VehicleType vehicleType;

    // Legacy type field (for backward compatibility)
    @Column(nullable = false, length = 16)
    private String type;

    @Column(nullable = false)
    private String make;

    private String model;

    @Column(name = "reg_number", nullable = false, length = 32)
    private String regNumber;

    private String color;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "image_path")
    private String imagePath;

    // RC (Registration Certificate) document
    @Column(name = "rc_url")
    private String rcUrl;

    @Column(name = "rc_path")
    private String rcPath;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Status status;
}
