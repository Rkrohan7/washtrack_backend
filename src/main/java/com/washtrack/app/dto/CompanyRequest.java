package com.washtrack.app.dto;

import com.washtrack.app.common.enums.Status;
import com.washtrack.app.common.enums.SubscriptionPlan;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CompanyRequest {

    @NotBlank
    private String name;

    @NotBlank
    private String code;

    private String address;

    private String city;

    private String state;

    private String pincode;

    private String phone;

    @Email
    private String email;

    private String gstNumber;

    private String logoUrl;

    private SubscriptionPlan plan;

    private LocalDate planStartDate;

    private LocalDate planEndDate;

    private Integer maxSocieties;

    private Integer maxCustomers;

    private Integer maxCleaners;

    private Status status;
}
