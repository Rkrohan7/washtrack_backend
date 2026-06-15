package com.washtrack.app.model;

import com.washtrack.app.common.BaseEntity;
import com.washtrack.app.common.enums.PlanType;
import com.washtrack.app.common.enums.Status;
import jakarta.persistence.*;
import lombok.*;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "plans",
        indexes = {
                @Index(name = "idx_plan_company", columnList = "company_id"),
                @Index(name = "idx_plan_type", columnList = "type"),
                @Index(name = "idx_plan_status", columnList = "status")
        })
public class Plan extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private PlanType type;

    @Column(length = 500)
    private String description;

    @Column(name = "wash_days_per_month", nullable = false)
    private Integer washDaysPerMonth;

    @Column(name = "custom_days_interval")
    private Integer customDaysInterval;

    @Column(name = "duration_days", nullable = false)
    private Integer durationDays;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "plan_wash_days", joinColumns = @JoinColumn(name = "plan_id"))
    @Column(name = "wash_day")
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Set<DayOfWeek> washDays = new HashSet<>();

    @Column(name = "base_price", nullable = false)
    private Integer basePrice;

    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private Status status;

    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<PlanPricing> pricingList = new ArrayList<>();
}
