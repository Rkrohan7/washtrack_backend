package com.washtrack.app.dto;

import com.washtrack.app.model.*;

import com.washtrack.app.common.enums.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CustomerRequest {

    @NotBlank
    private String name;

    @NotBlank
    private String phone;

    private String email;

    @NotNull
    private Long societyId;

    @NotBlank
    private String building;

    @NotBlank
    private String flatNo;

    @NotNull
    private Status status;

    private String photoUrl;
}
