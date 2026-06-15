package com.washtrack.app.dto;

import com.washtrack.app.model.*;

import com.washtrack.app.common.enums.Status;
import com.washtrack.app.model.Society;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

@Data
@Builder
public class SocietyDto {
    private Long id;
    private String name;
    private String code;
    private String city;
    private String address;
    private Integer ratePerWash;
    private String wings;
    private List<String> buildings;
    private Status status;
    private Integer totalCustomers;
    private Integer totalVehicles;
    private String logoUrl;
    private Instant createdAt;
    private Instant updatedAt;

    public static SocietyDto from(Society s) {
        return SocietyDto.builder()
                .id(s.getId())
                .name(s.getName())
                .code(s.getCode())
                .city(s.getCity())
                .address(s.getAddress())
                .ratePerWash(s.getRatePerWash())
                .wings(s.getBuildings() != null ? s.getBuildings() : "")
                .buildings(s.getBuildings() == null || s.getBuildings().isBlank()
                        ? List.of()
                        : Arrays.stream(s.getBuildings().split(",")).map(String::trim).toList())
                .status(s.getStatus())
                .totalCustomers(s.getTotalCustomers())
                .totalVehicles(s.getTotalVehicles())
                .logoUrl(s.getLogoUrl())
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }
}
