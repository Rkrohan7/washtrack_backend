package com.washtrack.app.model;

import com.washtrack.app.common.BaseEntity;
import com.washtrack.app.common.enums.KycStatus;
import com.washtrack.app.common.enums.Status;
import com.washtrack.app.common.enums.VerificationStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "cleaners",
        indexes = {
                @Index(name = "idx_cleaner_company", columnList = "company_id"),
                @Index(name = "idx_cleaner_phone", columnList = "phone"),
                @Index(name = "idx_cleaner_kyc_status", columnList = "kyc_status")
        })
public class Cleaner extends BaseEntity {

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

    @Column(nullable = false, length = 500)
    private String address;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Status status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private VerificationStatus verified;

    @Column(name = "photo_url")
    private String photoUrl;

    @Column(name = "photo_path")
    private String photoPath;

    @Column(name = "aadhar_url")
    private String aadharUrl;

    @Column(name = "aadhar_path")
    private String aadharPath;

    @Column(name = "daily_wage")
    private Integer dailyWage;

    @Column(name = "joined_at")
    private LocalDate joinedAt;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "cleaner_societies",
            joinColumns = @JoinColumn(name = "cleaner_id"))
    @Column(name = "society_id")
    @Builder.Default
    private Set<Long> societyIds = new HashSet<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "cleaner_paid_months",
            joinColumns = @JoinColumn(name = "cleaner_id"))
    @Column(name = "month", length = 7)
    @Builder.Default
    private Set<String> paidMonths = new HashSet<>();

    // Additional KYC fields
    @Column(name = "pan_number", length = 20)
    private String panNumber;

    @Column(name = "bank_account_number", length = 32)
    private String bankAccountNumber;

    @Column(name = "ifsc_code", length = 16)
    private String ifscCode;

    @Column(name = "bank_name", length = 100)
    private String bankName;

    @Enumerated(EnumType.STRING)
    @Column(name = "kyc_status", length = 16)
    @Builder.Default
    private KycStatus kycStatus = KycStatus.PENDING;

    // Cleaner login fields
    @Column(name = "password_hash")
    private String passwordHash;

    @Column(name = "last_login_at")
    private Instant lastLoginAt;
}
