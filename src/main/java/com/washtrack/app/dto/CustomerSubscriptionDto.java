package com.washtrack.app.dto;

import com.washtrack.app.common.enums.SubscriptionStatus;
import com.washtrack.app.model.CustomerSubscription;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder
public class CustomerSubscriptionDto {
    private Long id;
    private Long customerId;
    private String customerName;
    private Long vehicleId;
    private String vehicleRegNumber;
    private Long planId;
    private String planName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer amount;
    private SubscriptionStatus status;
    private Integer washesRemaining;
    private Integer washesUsed;
    private Instant createdAt;
    private Instant updatedAt;

    public static CustomerSubscriptionDto from(CustomerSubscription s) {
        return CustomerSubscriptionDto.builder()
                .id(s.getId())
                .customerId(s.getCustomer().getId())
                .customerName(s.getCustomer().getName())
                .vehicleId(s.getVehicle().getId())
                .vehicleRegNumber(s.getVehicle().getRegNumber())
                .planId(s.getPlan().getId())
                .planName(s.getPlan().getName())
                .startDate(s.getStartDate())
                .endDate(s.getEndDate())
                .amount(s.getAmount())
                .status(s.getStatus())
                .washesRemaining(s.getWashesRemaining())
                .washesUsed(s.getWashesUsed())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }
}
