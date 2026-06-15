package com.washtrack.app.model;

import com.washtrack.app.common.BaseEntity;
import com.washtrack.app.common.enums.NotificationType;
import com.washtrack.app.common.enums.UserRole;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "notifications",
        indexes = {
                @Index(name = "idx_notif_recipient", columnList = "recipient_id"),
                @Index(name = "idx_notif_created", columnList = "created_at")
        })
public class Notification extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "recipient_id", nullable = false)
    private Long recipientId;

    @Enumerated(EnumType.STRING)
    @Column(name = "recipient_role", nullable = false, length = 32)
    private UserRole recipientRole;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private NotificationType type;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 1000)
    private String body;

    // Comma-separated channels: whatsapp,push,inapp
    @Column(length = 64)
    private String channels;

    @Column(name = "related_id")
    private Long relatedId;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "is_read", nullable = false)
    @Builder.Default
    private Boolean read = false;

    @Column(name = "delivery_status", length = 200)
    private String deliveryStatus;

    @Column(name = "sent_at", nullable = false)
    private Instant sentAt;
}
