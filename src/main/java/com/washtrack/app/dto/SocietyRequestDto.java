package com.washtrack.app.dto;

import com.washtrack.app.common.enums.ApprovalStatus;
import com.washtrack.app.model.SocietyRequest;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class SocietyRequestDto {
    private Long id;
    private Long companyId;
    private String companyName;
    private String societyName;
    private String address;
    private String city;
    private String pincode;
    private String contactPerson;
    private String contactPhone;
    private ApprovalStatus status;
    private String rejectionReason;
    private Long requestedById;
    private String requestedByName;
    private Long reviewedBy;
    private Instant reviewedAt;
    private Instant createdAt;
    private Instant updatedAt;

    public static SocietyRequestDto from(SocietyRequest r) {
        return SocietyRequestDto.builder()
                .id(r.getId())
                .companyId(r.getCompany().getId())
                .companyName(r.getCompany().getName())
                .societyName(r.getSocietyName())
                .address(r.getAddress())
                .city(r.getCity())
                .pincode(r.getPincode())
                .contactPerson(r.getContactPerson())
                .contactPhone(r.getContactPhone())
                .status(r.getStatus())
                .rejectionReason(r.getRejectionReason())
                .requestedById(r.getRequestedBy() != null ? r.getRequestedBy().getId() : null)
                .requestedByName(r.getRequestedBy() != null ? r.getRequestedBy().getName() : null)
                .reviewedBy(r.getReviewedBy())
                .reviewedAt(r.getReviewedAt())
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .build();
    }
}
