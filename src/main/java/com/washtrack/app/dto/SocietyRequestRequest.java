package com.washtrack.app.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SocietyRequestRequest {

    @NotBlank
    private String societyName;

    private String address;

    private String city;

    private String pincode;

    @NotBlank
    private String contactPerson;

    @NotBlank
    private String contactPhone;
}
