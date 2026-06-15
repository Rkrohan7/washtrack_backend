package com.washtrack.app.dto;

import com.washtrack.app.model.*;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CleanerPayrollRow {
    private Long cleanerId;
    private String cleanerName;
    private long present;
    private long absent;
    private long workingDays;
    private Integer dailyWage;
    private long monthlyPayment;
    private boolean paid;
}
