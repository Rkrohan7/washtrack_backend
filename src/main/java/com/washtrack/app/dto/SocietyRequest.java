package com.washtrack.app.dto;

import com.washtrack.app.model.*;

import com.washtrack.app.common.enums.Status;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.List;

@Data
public class SocietyRequest {

    @NotBlank
    private String name;

    @NotBlank
    @Size(max = 32)
    private String code;

    @NotBlank
    private String city;

    private String address;

    @NotNull
    @Min(0)
    private Integer ratePerWash;

    @NotBlank
    private String wings;

    private List<String> buildings;

    @NotNull
    private Status status;

    private String logoUrl;
}
