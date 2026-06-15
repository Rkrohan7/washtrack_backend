package com.washtrack.app.dto;

import com.washtrack.app.model.*;

import com.washtrack.app.model.Admin;
import com.washtrack.app.common.enums.Status;
import com.washtrack.app.common.enums.UserRole;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
@Builder
public class AdminDto {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private UserRole role;
    private Status status;
    private String photoUrl;
    private Long companyId;
    private List<Long> societyIds;
    private Instant lastLoginAt;
    private Instant createdAt;
    private Instant updatedAt;

    public static AdminDto from(Admin a) {
        return AdminDto.builder()
                .id(a.getId())
                .name(a.getName())
                .email(a.getEmail())
                .phone(a.getPhone())
                .role(a.getRole())
                .status(a.getStatus())
                .photoUrl(a.getPhotoUrl())
                .companyId(a.getCompany() != null ? a.getCompany().getId() : null)
                .societyIds(a.getSocietyIds() == null ? List.of() : a.getSocietyIds().stream().toList())
                .lastLoginAt(a.getLastLoginAt())
                .createdAt(a.getCreatedAt())
                .updatedAt(a.getUpdatedAt())
                .build();
    }
}
