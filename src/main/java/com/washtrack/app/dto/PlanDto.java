package com.washtrack.app.dto;

import com.washtrack.app.common.enums.PlanType;
import com.washtrack.app.common.enums.Status;
import com.washtrack.app.model.Plan;
import lombok.Builder;
import lombok.Data;

import java.time.DayOfWeek;
import java.time.Instant;
import java.util.List;
import java.util.Set;

@Data
@Builder
public class PlanDto {
    private Long id;
    private Long companyId;
    private String companyName;
    private String name;
    private PlanType type;
    private String description;
    private Integer washDaysPerMonth;
    private Integer customDaysInterval;
    private Integer durationDays;
    private Set<DayOfWeek> washDays;
    private Integer basePrice;
    private Status status;
    private List<PlanPricingDto> pricingList;
    private Instant createdAt;
    private Instant updatedAt;

    public static PlanDto from(Plan p) {
        return PlanDto.builder()
                .id(p.getId())
                .companyId(p.getCompany().getId())
                .companyName(p.getCompany().getName())
                .name(p.getName())
                .type(p.getType())
                .description(p.getDescription())
                .washDaysPerMonth(p.getWashDaysPerMonth())
                .customDaysInterval(p.getCustomDaysInterval())
                .durationDays(p.getDurationDays())
                .washDays(p.getWashDays())
                .basePrice(p.getBasePrice())
                .status(p.getStatus())
                .pricingList(p.getPricingList() == null ? List.of() :
                        p.getPricingList().stream().map(PlanPricingDto::from).toList())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }
}
