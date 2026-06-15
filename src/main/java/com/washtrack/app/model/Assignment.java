package com.washtrack.app.model;

import com.washtrack.app.model.Cleaner;
import com.washtrack.app.common.BaseEntity;
import com.washtrack.app.model.Society;
import com.washtrack.app.model.Vehicle;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "assignments",
        uniqueConstraints = @UniqueConstraint(name = "uk_assignment_cleaner_vehicle",
                columnNames = {"cleaner_id", "vehicle_id"}),
        indexes = {
                @Index(name = "idx_assignment_cleaner", columnList = "cleaner_id"),
                @Index(name = "idx_assignment_society", columnList = "society_id"),
                @Index(name = "idx_assignment_active", columnList = "active")
        })
public class Assignment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cleaner_id", nullable = false)
    private Cleaner cleaner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "society_id", nullable = false)
    private Society society;

    private String building;

    @Column(nullable = false)
    private Boolean active;

    @Column(name = "created_by")
    private Long createdBy;
}
