package com.washtrack.app.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class DashboardDto {
    // Company-level stats
    private Long companyId;
    private String companyName;

    // Counts
    private Long totalSocieties;
    private Long totalCustomers;
    private Long totalCleaners;
    private Long totalVehicles;
    private Long activeSubscriptions;

    // Pending items
    private Long pendingKycApprovals;
    private Long pendingServiceRequests;
    private Long pendingSocietyRequests;

    // Today's stats
    private Long washesToday;
    private Long missedToday;

    // Financial stats
    private BigDecimal revenueThisMonth;
    private BigDecimal outstandingAmount;
}
