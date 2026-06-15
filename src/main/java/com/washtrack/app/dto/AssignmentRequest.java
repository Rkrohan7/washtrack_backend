package com.washtrack.app.dto;

import com.washtrack.app.model.*;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignmentRequest {

    @NotNull
    private Long cleanerId;

    @NotNull
    private Long vehicleId;

    private String building;

    private Boolean active;
}
