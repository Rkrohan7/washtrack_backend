package com.washtrack.app.dto;

import com.washtrack.app.model.*;

import com.washtrack.app.common.enums.AttendanceStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;

@Data
public class AttendanceRequest {

    @NotNull
    private Long vehicleId;

    @NotNull
    private Long cleanerId;

    @NotNull
    private LocalDate date;

    @NotNull
    private AttendanceStatus status;

    private String photoUrl;
    private String photoPath;
    private String note;

    private Instant startTime;

    private Double locationLat;
    private Double locationLng;
    private String locationAddress;
    private Double locationAccuracy;

    private Instant markedAt;

    private String source;
}
