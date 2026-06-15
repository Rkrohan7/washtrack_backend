package com.washtrack.app.dto;

import com.washtrack.app.common.enums.Status;
import com.washtrack.app.common.enums.SubscriptionPlan;
import com.washtrack.app.model.Company;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder
public class CompanyDto {
    private Long id;
    private String name;
    private String code;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private String phone;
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
    private Integer societyCount;
    private Integer customerCount;
    private Integer cleanerCount;
    private Integer vehicleCount;
    private Instant createdAt;
    private Instant updatedAt;

    public static CompanyDto from(Company c) {
        return CompanyDto.builder()
                .id(c.getId())
                .name(c.getName())
                .code(c.getCode())
                .address(c.getAddress())
                .city(c.getCity())
                .state(c.getState())
                .pincode(c.getPincode())
                .phone(c.getPhone())
                .email(c.getEmail())
                .gstNumber(c.getGstNumber())
                .logoUrl(c.getLogoUrl())
                .plan(c.getPlan())
                .planStartDate(c.getPlanStartDate())
                .planEndDate(c.getPlanEndDate())
                .maxSocieties(c.getMaxSocieties())
                .maxCustomers(c.getMaxCustomers())
                .maxCleaners(c.getMaxCleaners())
                .status(c.getStatus())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }

    public static CompanyDto from(Company c, int societyCount, int customerCount, int cleanerCount, int vehicleCount) {
        CompanyDto dto = from(c);
        dto.setSocietyCount(societyCount);
        dto.setCustomerCount(customerCount);
        dto.setCleanerCount(cleanerCount);
        dto.setVehicleCount(vehicleCount);
        return dto;
    }
}
