package com.washtrack.app.model;

import com.washtrack.app.common.BaseEntity;
import com.washtrack.app.common.enums.ImageType;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "wash_images",
        indexes = {
                @Index(name = "idx_wash_image_attendance", columnList = "attendance_id")
        })
public class WashImage extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attendance_id", nullable = false)
    private Attendance attendance;

    @Enumerated(EnumType.STRING)
    @Column(name = "image_type", nullable = false, length = 16)
    private ImageType imageType;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "image_path", length = 500)
    private String imagePath;

    private Double latitude;

    private Double longitude;

    @Column(name = "captured_at")
    private Instant capturedAt;
}
