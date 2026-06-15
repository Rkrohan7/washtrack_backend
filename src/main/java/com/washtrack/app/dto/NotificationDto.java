package com.washtrack.app.dto;

import com.washtrack.app.model.*;

import com.washtrack.app.common.enums.NotificationType;
import com.washtrack.app.common.enums.UserRole;
import com.washtrack.app.model.Notification;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

@Data
@Builder
public class NotificationDto {
    private Long id;
    private Long recipientId;
    private UserRole recipientRole;
    private NotificationType type;
    private String title;
    private String body;
    private List<String> channels;
    private Long relatedId;
    private String imageUrl;
    private Boolean read;
    private String deliveryStatus;
    private Instant sentAt;
    private Instant createdAt;

    public static NotificationDto from(Notification n) {
        return NotificationDto.builder()
                .id(n.getId())
                .recipientId(n.getRecipientId())
                .recipientRole(n.getRecipientRole())
                .type(n.getType())
                .title(n.getTitle())
                .body(n.getBody())
                .channels(n.getChannels() == null || n.getChannels().isBlank()
                        ? List.of()
                        : Arrays.stream(n.getChannels().split(",")).map(String::trim).toList())
                .relatedId(n.getRelatedId())
                .imageUrl(n.getImageUrl())
                .read(n.getRead())
                .deliveryStatus(n.getDeliveryStatus())
                .sentAt(n.getSentAt())
                .createdAt(n.getCreatedAt())
                .build();
    }
}
