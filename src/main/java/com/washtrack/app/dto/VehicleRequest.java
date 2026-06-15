package com.washtrack.app.dto;

import com.washtrack.app.model.*;

import com.washtrack.app.common.enums.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class VehicleRequest {

    @NotNull
    private Long customerId;

    @NotBlank
    private String type;

    @NotBlank
    private String make;

    private String model;

    @NotBlank
    private String regNumber;

    private String color;

    private String imageUrl;

    private String imagePath;

    private Status status;
}
