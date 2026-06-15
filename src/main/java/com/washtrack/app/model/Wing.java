package com.washtrack.app.model;

import com.washtrack.app.common.BaseEntity;
import com.washtrack.app.common.enums.Status;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "wings",
        uniqueConstraints = @UniqueConstraint(name = "uk_wing_society_name", columnNames = {"society_id", "name"}),
        indexes = {
                @Index(name = "idx_wing_society", columnList = "society_id"),
                @Index(name = "idx_wing_status", columnList = "status")
        })
public class Wing extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "society_id", nullable = false)
    private Society society;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "total_floors")
    private Integer totalFloors;

    @Column(name = "flats_per_floor")
    private Integer flatsPerFloor;

    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private Status status;
}
