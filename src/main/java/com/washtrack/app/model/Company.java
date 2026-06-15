package com.washtrack.app.model;

import com.washtrack.app.common.BaseEntity;
import com.washtrack.app.common.enums.Status;
import com.washtrack.app.common.enums.SubscriptionPlan;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "companies",
        uniqueConstraints = @UniqueConstraint(name = "uk_company_code", columnNames = {"code"}),
        indexes = {
                @Index(name = "idx_company_status", columnList = "status")
        })
public class Company extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 32)
    private String code;

    @Column(length = 500)
    private String address;

    @Column(length = 100)
    private String city;

    @Column(length = 100)
    private String state;

    @Column(length = 10)
    private String pincode;

    @Column(length = 20)
    private String phone;

    @Column(length = 255)
    private String email;

    @Column(name = "gst_number", length = 20)
    private String gstNumber;

    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    @Column(name = "logo_path", length = 500)
    private String logoPath;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Status status;

    @Enumerated(EnumType.STRING)
    @Column(length = 32)
    private SubscriptionPlan plan;

    @Column(name = "plan_start_date")
    private LocalDate planStartDate;

    @Column(name = "plan_end_date")
    private LocalDate planEndDate;

    @Column(name = "max_societies")
    private Integer maxSocieties;

    @Column(name = "max_customers")
    private Integer maxCustomers;

    @Column(name = "max_cleaners")
    private Integer maxCleaners;

    @OneToMany(mappedBy = "company", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Society> societies = new ArrayList<>();
}
