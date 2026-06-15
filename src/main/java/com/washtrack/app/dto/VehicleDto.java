package com.washtrack.app.dto;

import com.washtrack.app.model.*;

import com.washtrack.app.common.enums.Status;
import com.washtrack.app.model.Vehicle;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class VehicleDto {
    private Long id;
    private Long customerId;
    private String customerName;
    private Long societyId;
    private String societyName;
    private String type;
    private String make;
    private String model;
    private String regNumber;
    private String color;
    private String imageUrl;
    private String imagePath;
    private Status status;
    private Instant createdAt;
    private Instant updatedAt;

    public static VehicleDto from(Vehicle v) {
        return VehicleDto.builder()
                .id(v.getId())
                .customerId(v.getCustomer().getId())
                .customerName(v.getCustomer().getName())
                .societyId(v.getSociety().getId())
                .societyName(v.getSociety().getName())
                .type(v.getType())
                .make(v.getMake())
                .model(v.getModel())
                .regNumber(v.getRegNumber())
                .color(v.getColor())
                .imageUrl(v.getImageUrl())
                .imagePath(v.getImagePath())
                .status(v.getStatus())
                .createdAt(v.getCreatedAt())
                .updatedAt(v.getUpdatedAt())
                .build();
    }
}
