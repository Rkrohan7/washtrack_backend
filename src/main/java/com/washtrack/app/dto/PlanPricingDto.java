package com.washtrack.app.dto;

import com.washtrack.app.common.enums.VehicleType;
import com.washtrack.app.model.PlanPricing;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PlanPricingDto {
    private Long id;
    private Long planId;
    private Long societyId;
    private String societyName;
    private VehicleType vehicleType;
    private Integer price;

    public static PlanPricingDto from(PlanPricing p) {
        return PlanPricingDto.builder()
                .id(p.getId())
                .planId(p.getPlan().getId())
                .societyId(p.getSociety().getId())
                .societyName(p.getSociety().getName())
                .vehicleType(p.getVehicleType())
                .price(p.getPrice())
                .build();
    }
}
