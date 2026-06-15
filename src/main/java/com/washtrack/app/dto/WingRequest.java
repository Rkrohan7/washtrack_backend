package com.washtrack.app.dto;

import com.washtrack.app.common.enums.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class WingRequest {

    @NotNull
    private Long societyId;

    @NotBlank
    private String name;

    private Integer totalFloors;

    private Integer flatsPerFloor;

    private Status status;
}
