package com.washtrack.app.model;

import com.washtrack.app.common.BaseEntity;
import com.washtrack.app.common.enums.Status;
import com.washtrack.app.common.enums.UserRole;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "admins",
        uniqueConstraints = @UniqueConstraint(name = "uk_admin_email", columnNames = "email"),
        indexes = {
                @Index(name = "idx_admin_company", columnList = "company_id"),
                @Index(name = "idx_admin_role", columnList = "role")
        })
public class Admin extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Company relationship (null for SUPER_ADMIN)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String email;

    private String phone;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private UserRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Status status;

    @Column(name = "photo_url")
    private String photoUrl;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "admin_societies",
            joinColumns = @JoinColumn(name = "admin_id"))
    @Column(name = "society_id")
    @Builder.Default
    private Set<Long> societyIds = new HashSet<>();

    @Column(name = "last_login_at")
    private Instant lastLoginAt;
}
