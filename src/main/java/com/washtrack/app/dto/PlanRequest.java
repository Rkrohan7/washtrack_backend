package com.washtrack.app.dto;

import com.washtrack.app.common.enums.PlanType;
import com.washtrack.app.common.enums.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.DayOfWeek;
import java.util.Set;

@Data
public class PlanRequest {

    @NotBlank
    private String name;

    @NotNull
    private PlanType type;

    private String description;

    @NotNull
    private Integer washDaysPerMonth;

    private Integer customDaysInterval;

    @NotNull
    private Integer durationDays;

    private Set<DayOfWeek> washDays;

    @NotNull
    private Integer basePrice;

    private Status status;
}
