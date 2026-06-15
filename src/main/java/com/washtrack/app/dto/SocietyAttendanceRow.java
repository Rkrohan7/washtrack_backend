package com.washtrack.app.dto;

import com.washtrack.app.model.*;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SocietyAttendanceRow {
    private Long societyId;
    private String societyName;
    private long present;
    private long absent;
    private double serviceRate;
}
