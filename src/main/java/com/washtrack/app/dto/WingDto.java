package com.washtrack.app.dto;

import com.washtrack.app.common.enums.Status;
import com.washtrack.app.model.Wing;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class WingDto {
    private Long id;
    private Long societyId;
    private String societyName;
    private String name;
    private Integer totalFloors;
    private Integer flatsPerFloor;
    private Status status;
    private Instant createdAt;
    private Instant updatedAt;

    public static WingDto from(Wing w) {
        return WingDto.builder()
                .id(w.getId())
                .societyId(w.getSociety().getId())
                .societyName(w.getSociety().getName())
                .name(w.getName())
                .totalFloors(w.getTotalFloors())
                .flatsPerFloor(w.getFlatsPerFloor())
                .status(w.getStatus())
                .createdAt(w.getCreatedAt())
                .updatedAt(w.getUpdatedAt())
                .build();
    }
}
