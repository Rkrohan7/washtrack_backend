package com.washtrack.app.dto;

import com.washtrack.app.model.*;

import com.washtrack.app.model.Attendance;
import com.washtrack.app.common.enums.AttendanceStatus;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder
public class AttendanceDto {
    private Long id;
    private Long vehicleId;
    private String vehicleRegNumber;
    private Long cleanerId;
    private String cleanerName;
    private Long customerId;
    private String customerName;
    private Long societyId;
    private String societyName;
    private LocalDate date;
    private AttendanceStatus status;
    private String photoUrl;
    private String photoPath;
    private String note;
    private Instant startTime;
    private Double locationLat;
    private Double locationLng;
    private String locationAddress;
    private Instant markedAt;
    private Instant syncedAt;
    private String source;
    private Boolean notified;
    private Instant createdAt;

    public static AttendanceDto from(Attendance a) {
        return AttendanceDto.builder()
                .id(a.getId())
                .vehicleId(a.getVehicle().getId())
                .vehicleRegNumber(a.getVehicle().getRegNumber())
                .cleanerId(a.getCleaner().getId())
                .cleanerName(a.getCleaner().getName())
                .customerId(a.getCustomer().getId())
                .customerName(a.getCustomer().getName())
                .societyId(a.getSociety().getId())
                .societyName(a.getSociety().getName())
                .date(a.getDate())
                .status(a.getStatus())
                .photoUrl(a.getPhotoUrl())
                .photoPath(a.getPhotoPath())
                .note(a.getNote())
                .startTime(a.getStartTime())
                .locationLat(a.getLocationLat())
                .locationLng(a.getLocationLng())
                .locationAddress(a.getLocationAddress())
                .markedAt(a.getMarkedAt())
                .syncedAt(a.getSyncedAt())
                .source(a.getSource())
                .notified(a.getNotified())
                .createdAt(a.getCreatedAt())
                .build();
    }
}
