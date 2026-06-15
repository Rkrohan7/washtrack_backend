package com.washtrack.app.repository;

import com.washtrack.app.model.*;

import com.washtrack.app.common.enums.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    Page<Notification> findAllByRecipientIdAndRecipientRole(Long recipientId, UserRole role, Pageable pageable);
    long countByRecipientIdAndRecipientRoleAndReadFalse(Long recipientId, UserRole role);
}
