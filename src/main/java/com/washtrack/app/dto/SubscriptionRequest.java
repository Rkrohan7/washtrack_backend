package com.washtrack.app.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class SubscriptionRequest {

    @NotNull
    private Long customerId;

    @NotNull
    private Long vehicleId;

    @NotNull
    private Long planId;

    @NotNull
    private LocalDate startDate;
}
