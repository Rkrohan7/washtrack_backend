package com.washtrack.app.dto;

import com.washtrack.app.model.*;

import com.washtrack.app.common.enums.Status;
import com.washtrack.app.common.enums.VerificationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class CleanerRequest {

    @NotBlank
    private String name;

    @NotBlank
    private String phone;

    private String email;

    @NotBlank
    private String address;

    @NotNull
    private Status status;

    private VerificationStatus verified;

    private String photoUrl;
    private String photoPath;
    private String aadharUrl;
    private String aadharPath;

    private Integer dailyWage;

    private LocalDate joinedAt;

    @NotEmpty
    private List<Long> societyIds;
}
