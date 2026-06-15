package com.washtrack.app.model;

import com.washtrack.app.common.BaseEntity;
import com.washtrack.app.common.enums.KycStatus;
import com.washtrack.app.common.enums.Status;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "customers",
        indexes = {
                @Index(name = "idx_customer_company", columnList = "company_id"),
                @Index(name = "idx_customer_society", columnList = "society_id"),
                @Index(name = "idx_customer_wing", columnList = "wing_id"),
                @Index(name = "idx_customer_phone", columnList = "phone"),
                @Index(name = "idx_customer_kyc_status", columnList = "kyc_status")
        })
public class Customer extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 32)
    private String phone;

    private String email;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "society_id", nullable = false)
    private Society society;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wing_id")
    private Wing wing;

    @Column(nullable = false)
    private String building;

    @Column(name = "flat_no", nullable = false, length = 32)
    private String flatNo;

    @Column(name = "parking_no", length = 32)
    private String parkingNo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Status status;

    @Column(name = "photo_url")
    private String photoUrl;

    @Column(name = "vehicle_count")
    private Integer vehicleCount;

    // KYC fields
    @Enumerated(EnumType.STRING)
    @Column(name = "kyc_status", length = 16)
    @Builder.Default
    private KycStatus kycStatus = KycStatus.PENDING;

    @Column(name = "kyc_rejection_reason", length = 500)
    private String kycRejectionReason;

    @Column(name = "kyc_approved_by")
    private Long kycApprovedBy;

    @Column(name = "kyc_approved_at")
    private Instant kycApprovedAt;

    // Customer login fields
    @Column(name = "password_hash")
    private String passwordHash;

    @Column(name = "last_login_at")
    private Instant lastLoginAt;
}
