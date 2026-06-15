package com.washtrack.app.dto;

import com.washtrack.app.model.*;

import com.washtrack.app.common.enums.Status;
import com.washtrack.app.model.Customer;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class CustomerDto {
    private Long id;
    private String name;
    private String phone;
    private String email;
    private Long societyId;
    private String societyName;
    private String building;
    private String flatNo;
    private Status status;
    private String photoUrl;
    private Integer vehicleCount;
    private Instant createdAt;
    private Instant updatedAt;

    public static CustomerDto from(Customer c) {
        return CustomerDto.builder()
                .id(c.getId())
                .name(c.getName())
                .phone(c.getPhone())
                .email(c.getEmail())
                .societyId(c.getSociety().getId())
                .societyName(c.getSociety().getName())
                .building(c.getBuilding())
                .flatNo(c.getFlatNo())
                .status(c.getStatus())
                .photoUrl(c.getPhotoUrl())
                .vehicleCount(c.getVehicleCount())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }
}
