package com.washtrack.app.dto;

import com.washtrack.app.model.*;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AdjustmentRequest {

    @NotNull
    private Integer adjustment;

    private String adjustmentNote;
}
