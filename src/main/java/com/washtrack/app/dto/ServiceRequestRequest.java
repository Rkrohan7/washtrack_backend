package com.washtrack.app.dto;

import com.washtrack.app.common.enums.ServiceRequestType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ServiceRequestRequest {

    @NotNull
    private Long vehicleId;

    private Long planId;

    @NotNull
    private ServiceRequestType requestType;

    private String note;
}
