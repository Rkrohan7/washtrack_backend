package com.washtrack.app.model;

import com.washtrack.app.common.BaseEntity;
import com.washtrack.app.common.enums.AttendanceStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "attendance",
        uniqueConstraints = @UniqueConstraint(name = "uk_attendance_vehicle_date",
                columnNames = {"vehicle_id", "date"}),
        indexes = {
                @Index(name = "idx_attendance_company", columnList = "company_id"),
                @Index(name = "idx_attendance_date", columnList = "date"),
                @Index(name = "idx_attendance_society_date", columnList = "society_id,date"),
                @Index(name = "idx_attendance_cleaner_date", columnList = "cleaner_id,date"),
                @Index(name = "idx_attendance_customer_date", columnList = "customer_id,date")
        })
public class Attendance extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cleaner_id", nullable = false)
    private Cleaner cleaner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "society_id", nullable = false)
    private Society society;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(nullable = false)
    private LocalDate date;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private AttendanceStatus status;

    @Column(name = "photo_url")
    private String photoUrl;

    @Column(name = "photo_path")
    private String photoPath;

    @Column(length = 500)
    private String note;

    @Column(name = "start_time")
    private Instant startTime;

    @Column(name = "entry_time")
    private Instant entryTime;

    @Column(name = "exit_time")
    private Instant exitTime;

    @Column(name = "location_lat")
    private Double locationLat;

    @Column(name = "location_lng")
    private Double locationLng;

    @Column(name = "location_address", length = 500)
    private String locationAddress;

    @Column(name = "location_accuracy")
    private Double locationAccuracy;

    @Column(name = "marked_at", nullable = false)
    private Instant markedAt;

    @Column(name = "synced_at")
    private Instant syncedAt;

    @Column(length = 32)
    private String source;

    @Column(nullable = false)
    @Builder.Default
    private Boolean notified = false;

    @OneToMany(mappedBy = "attendance", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<WashImage> washImages = new ArrayList<>();
}
