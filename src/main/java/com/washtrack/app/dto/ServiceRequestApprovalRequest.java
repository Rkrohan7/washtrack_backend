package com.washtrack.app.dto;

import com.washtrack.app.common.enums.ApprovalStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ServiceRequestApprovalRequest {

    @NotNull
    private ApprovalStatus status;

    private Long assignedCleanerId;

    private String rejectionReason;
}
