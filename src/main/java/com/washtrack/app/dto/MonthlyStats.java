package com.washtrack.app.dto;

import com.washtrack.app.model.*;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MonthlyStats {
    private long totalRecords;
    private long washes;
    private long missed;
    private double serviceRate;
    private long billedAmount;
    private long collectedAmount;
    private long outstandingAmount;
}
