package com.washtrack.app.controller;

import com.washtrack.app.model.*;
import com.washtrack.app.service.*;
import com.washtrack.app.dto.*;

import com.washtrack.app.common.ApiResponse;
import com.washtrack.app.dto.CleanerPayrollRow;
import com.washtrack.app.dto.MonthlyStats;
import com.washtrack.app.dto.SocietyAttendanceRow;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reports")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','COMPANY_ADMIN')")
@RequiredArgsConstructor
public class ReportsController {

    private final ReportsService service;

    @GetMapping("/monthly")
    public ApiResponse<MonthlyStats> monthly(@RequestParam String month,
                                             @RequestParam(required = false) Long societyId) {
        return ApiResponse.ok(service.monthly(month, societyId));
    }

    @GetMapping("/attendance-by-society")
    public ApiResponse<List<SocietyAttendanceRow>> attendanceBySociety(
            @RequestParam String month,
            @RequestParam(required = false) Long societyId) {
        return ApiResponse.ok(service.attendanceBySociety(month, societyId));
    }

    @GetMapping("/cleaner-payroll")
    public ApiResponse<List<CleanerPayrollRow>> cleanerPayroll(
            @RequestParam String month,
            @RequestParam(required = false) Long societyId) {
        return ApiResponse.ok(service.cleanerPayroll(month, societyId));
    }
}
