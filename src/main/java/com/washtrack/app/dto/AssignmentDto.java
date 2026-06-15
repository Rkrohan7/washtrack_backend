package com.washtrack.app.dto;

import com.washtrack.app.model.*;

import com.washtrack.app.model.Assignment;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class AssignmentDto {
    private Long id;
    private Long cleanerId;
    private String cleanerName;
    private Long vehicleId;
    private String vehicleRegNumber;
    private Long customerId;
    private String customerName;
    private Long societyId;
    private String societyName;
    private String building;
    private Boolean active;
    private Long createdBy;
    private Instant createdAt;

    public static AssignmentDto from(Assignment a) {
        return AssignmentDto.builder()
                .id(a.getId())
                .cleanerId(a.getCleaner().getId())
                .cleanerName(a.getCleaner().getName())
                .vehicleId(a.getVehicle().getId())
                .vehicleRegNumber(a.getVehicle().getRegNumber())
                .customerId(a.getVehicle().getCustomer().getId())
                .customerName(a.getVehicle().getCustomer().getName())
                .societyId(a.getSociety().getId())
                .societyName(a.getSociety().getName())
                .building(a.getBuilding())
                .active(a.getActive())
                .createdBy(a.getCreatedBy())
                .createdAt(a.getCreatedAt())
                .build();
    }
}
