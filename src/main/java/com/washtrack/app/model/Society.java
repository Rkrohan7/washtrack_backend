package com.washtrack.app.model;

import com.washtrack.app.common.BaseEntity;
import com.washtrack.app.common.enums.Status;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "societies",
        uniqueConstraints = @UniqueConstraint(name = "uk_society_code", columnNames = "code"),
        indexes = {
                @Index(name = "idx_society_company", columnList = "company_id"),
                @Index(name = "idx_society_status", columnList = "status")
        })
public class Society extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 32)
    private String code;

    @Column(nullable = false)
    private String city;

    private String address;

    @Column(name = "rate_per_wash", nullable = false)
    private Integer ratePerWash;

    // Deprecated: use wingsList relationship instead
    @Column(name = "wings_count")
    private Integer wingsCount;

    // Comma-separated building/wing names
    @Column(length = 1000)
    private String buildings;

    // Wings string (comma-separated)
    @Column(length = 255)
    private String wings;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Status status;

    @Column(name = "total_customers")
    private Integer totalCustomers;

    @Column(name = "total_vehicles")
    private Integer totalVehicles;

    @Column(name = "logo_url")
    private String logoUrl;

    @OneToMany(mappedBy = "society", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Wing> wingsList = new ArrayList<>();
}
