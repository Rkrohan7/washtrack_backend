package com.washtrack.app.service;
import com.washtrack.app.dto.*;
import com.washtrack.app.repository.*;

import com.washtrack.app.model.*;

import com.washtrack.app.common.enums.NotificationType;
import com.washtrack.app.common.enums.UserRole;
import com.washtrack.app.common.exception.ResourceNotFoundException;
import com.washtrack.app.dto.NotificationDto;
import com.washtrack.app.security.AuthPrincipal;
import com.washtrack.app.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository repository;
    private final CurrentUser currentUser;

    public List<NotificationDto> listMine(int page, int size) {
        AuthPrincipal me = currentUser.get();
        Page<Notification> result = repository.findAllByRecipientIdAndRecipientRole(
                me.getUserId(), me.getRole(),
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        return result.getContent().stream().map(NotificationDto::from).toList();
    }

    public long unreadCount() {
        AuthPrincipal me = currentUser.get();
        return repository.countByRecipientIdAndRecipientRoleAndReadFalse(me.getUserId(), me.getRole());
    }

    @Transactional
    public NotificationDto markRead(Long id) {
        AuthPrincipal me = currentUser.get();
        Notification n = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", id.toString()));
        if (!n.getRecipientId().equals(me.getUserId()) || n.getRecipientRole() != me.getRole()) {
            throw new ResourceNotFoundException("Notification", id.toString());
        }
        n.setRead(true);
        return NotificationDto.from(repository.save(n));
    }

    /** Internal helper used by other services to persist a notification event. */
    @Transactional
    public Notification create(Long recipientId, UserRole role, NotificationType type,
                               String title, String body, Long relatedId,
                               String imageUrl, List<String> channels) {
        Notification n = Notification.builder()
                .recipientId(recipientId)
                .recipientRole(role)
                .type(type)
                .title(title)
                .body(body)
                .channels(channels == null ? null : String.join(",", channels))
                .relatedId(relatedId)
                .imageUrl(imageUrl)
                .read(false)
                .sentAt(Instant.now())
                .build();
        return repository.save(n);
    }
}
