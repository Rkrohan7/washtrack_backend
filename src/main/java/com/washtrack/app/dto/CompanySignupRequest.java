package com.washtrack.app.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CompanySignupRequest {

    // Company fields
    @NotBlank(message = "Company name is required")
    private String companyName;

    @NotBlank(message = "Company code is required")
    @Size(min = 2, max = 32, message = "Company code must be 2-32 characters")
    private String companyCode;

    private String address;
    private String city;
    private String state;
    private String pincode;
    private String companyPhone;
    @Email(message = "Invalid company email")
    private String companyEmail;
    private String gstNumber;

    // Admin fields
    @NotBlank(message = "Admin name is required")
    private String adminName;

    @Email(message = "Invalid email")
    @NotBlank(message = "Admin email is required")
    private String adminEmail;

    private String adminPhone;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 100, message = "Password must be 6-100 characters")
    private String password;
}
