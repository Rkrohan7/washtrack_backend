package com.washtrack.app.dto;

import com.washtrack.app.model.*;

import com.washtrack.app.model.Cleaner;
import com.washtrack.app.common.enums.Status;
import com.washtrack.app.common.enums.VerificationStatus;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class CleanerDto {
    private Long id;
    private String name;
    private String phone;
    private String email;
    private String address;
    private Status status;
    private VerificationStatus verified;
    private String photoUrl;
    private String photoPath;
    private String aadharUrl;
    private String aadharPath;
    private Integer dailyWage;
    private LocalDate joinedAt;
    private List<Long> societyIds;
    private List<String> paidMonths;
    private Instant createdAt;
    private Instant updatedAt;

    public static CleanerDto from(Cleaner c) {
        return CleanerDto.builder()
                .id(c.getId())
                .name(c.getName())
                .phone(c.getPhone())
                .email(c.getEmail())
                .address(c.getAddress())
                .status(c.getStatus())
                .verified(c.getVerified())
                .photoUrl(c.getPhotoUrl())
                .photoPath(c.getPhotoPath())
                .aadharUrl(c.getAadharUrl())
                .aadharPath(c.getAadharPath())
                .dailyWage(c.getDailyWage())
                .joinedAt(c.getJoinedAt())
                .societyIds(c.getSocietyIds() == null ? List.of() : c.getSocietyIds().stream().toList())
                .paidMonths(c.getPaidMonths() == null ? List.of() : c.getPaidMonths().stream().toList())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }
}
