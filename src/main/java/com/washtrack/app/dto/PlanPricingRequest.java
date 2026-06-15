package com.washtrack.app.dto;

import com.washtrack.app.common.enums.VehicleType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PlanPricingRequest {

    @NotNull
    private Long planId;

    @NotNull
    private Long societyId;

    @NotNull
    private VehicleType vehicleType;

    @NotNull
    private Integer price;
}
