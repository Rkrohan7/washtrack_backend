package com.washtrack.app.dto;

import com.washtrack.app.common.enums.ApprovalStatus;
import com.washtrack.app.common.enums.ServiceRequestType;
import com.washtrack.app.model.ServiceRequest;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class ServiceRequestDto {
    private Long id;
    private Long customerId;
    private String customerName;
    private Long vehicleId;
    private String vehicleRegNumber;
    private Long companyId;
    private Long planId;
    private String planName;
    private ServiceRequestType requestType;
    private ApprovalStatus status;
    private String note;
    private String rejectionReason;
    private Long assignedCleanerId;
    private String assignedCleanerName;
    private Long reviewedBy;
    private Instant reviewedAt;
    private Instant createdAt;
    private Instant updatedAt;

    public static ServiceRequestDto from(ServiceRequest r) {
        return ServiceRequestDto.builder()
                .id(r.getId())
                .customerId(r.getCustomer().getId())
                .customerName(r.getCustomer().getName())
                .vehicleId(r.getVehicle().getId())
                .vehicleRegNumber(r.getVehicle().getRegNumber())
                .companyId(r.getCompany().getId())
                .planId(r.getRequestedPlan() != null ? r.getRequestedPlan().getId() : null)
                .planName(r.getRequestedPlan() != null ? r.getRequestedPlan().getName() : null)
                .requestType(r.getRequestType())
                .status(r.getStatus())
                .note(r.getNote())
                .rejectionReason(r.getRejectionReason())
                .assignedCleanerId(r.getAssignedCleaner() != null ? r.getAssignedCleaner().getId() : null)
                .assignedCleanerName(r.getAssignedCleaner() != null ? r.getAssignedCleaner().getName() : null)
                .reviewedBy(r.getReviewedBy())
                .reviewedAt(r.getReviewedAt())
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .build();
    }
}
