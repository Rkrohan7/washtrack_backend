package com.washtrack.app.dto;

import com.washtrack.app.common.enums.KycOwnerType;
import com.washtrack.app.common.enums.KycStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class KycApprovalRequest {

    @NotNull
    private KycOwnerType ownerType;

    @NotNull
    private Long ownerId;

    @NotNull
    private KycStatus status;

    private String rejectionReason;
}
