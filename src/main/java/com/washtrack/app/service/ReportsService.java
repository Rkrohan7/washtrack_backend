package com.washtrack.app.service;
import com.washtrack.app.dto.*;
import com.washtrack.app.repository.*;

import com.washtrack.app.model.*;

import com.washtrack.app.repository.AttendanceRepository;
import com.washtrack.app.model.Bill;
import com.washtrack.app.repository.BillRepository;
import com.washtrack.app.model.Cleaner;
import com.washtrack.app.repository.CleanerRepository;
import com.washtrack.app.common.enums.AttendanceStatus;
import com.washtrack.app.common.exception.BadRequestException;
import com.washtrack.app.dto.CleanerPayrollRow;
import com.washtrack.app.dto.MonthlyStats;
import com.washtrack.app.dto.SocietyAttendanceRow;
import com.washtrack.app.security.AuthPrincipal;
import com.washtrack.app.security.CurrentUser;
import com.washtrack.app.model.Society;
import com.washtrack.app.repository.SocietyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ReportsService {

    private final AttendanceRepository attendanceRepository;
    private final BillRepository billRepository;
    private final CleanerRepository cleanerRepository;
    private final SocietyRepository societyRepository;
    private final CurrentUser currentUser;

    public MonthlyStats monthly(String month, Long societyId) {
        YearMonth ym = parseMonth(month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        List<Long> scope = scope(societyId);

        // Attendance counts
        long present = 0, absent = 0;
        List<Object[]> rows = attendanceRepository.aggregateBySocietyAndStatus(
                start, end, scope.isEmpty() ? null : scope);
        for (Object[] r : rows) {
            AttendanceStatus status = (AttendanceStatus) r[1];
            long cnt = ((Number) r[2]).longValue();
            if (status == AttendanceStatus.PRESENT) present += cnt;
            else if (status == AttendanceStatus.ABSENT) absent += cnt;
        }
        long total = present + absent;
        double serviceRate = total == 0 ? 0.0 : (double) present / total * 100.0;

        // Billing for the month
        long billed = 0, collected = 0;
        List<Bill> bills;
        if (societyId != null) {
            bills = billRepository.findAllBySocietyIdAndMonth(societyId, month);
        } else {
            bills = billRepository.findAll().stream()
                    .filter(b -> b.getMonth().equals(month))
                    .filter(b -> scope.isEmpty() || scope.contains(b.getSociety().getId()))
                    .toList();
        }
        for (Bill b : bills) {
            billed += b.getTotalAmount();
            collected += b.getAmountPaid() == null ? 0 : b.getAmountPaid();
        }

        return MonthlyStats.builder()
                .totalRecords(total)
                .washes(present)
                .missed(absent)
                .serviceRate(round(serviceRate))
                .billedAmount(billed)
                .collectedAmount(collected)
                .outstandingAmount(billed - collected)
                .build();
    }

    public List<SocietyAttendanceRow> attendanceBySociety(String month, Long societyId) {
        YearMonth ym = parseMonth(month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        List<Long> scope = scope(societyId);

        Map<Long, long[]> bySociety = new HashMap<>(); // [present, absent]
        List<Object[]> rows = attendanceRepository.aggregateBySocietyAndStatus(
                start, end, scope.isEmpty() ? null : scope);
        for (Object[] r : rows) {
            Long sid = ((Number) r[0]).longValue();
            AttendanceStatus status = (AttendanceStatus) r[1];
            long cnt = ((Number) r[2]).longValue();
            long[] pair = bySociety.computeIfAbsent(sid, k -> new long[2]);
            if (status == AttendanceStatus.PRESENT) pair[0] += cnt;
            else if (status == AttendanceStatus.ABSENT) pair[1] += cnt;
        }

        List<Long> ids = new ArrayList<>(bySociety.keySet());
        Map<Long, Society> societies = ids.isEmpty()
                ? Map.of()
                : societyRepository.findAllByIdIn(ids).stream()
                        .collect(java.util.stream.Collectors.toMap(Society::getId, s -> s));

        return bySociety.entrySet().stream()
                .map(e -> {
                    long p = e.getValue()[0], a = e.getValue()[1];
                    long total = p + a;
                    Society s = societies.get(e.getKey());
                    return SocietyAttendanceRow.builder()
                            .societyId(e.getKey())
                            .societyName(s == null ? "—" : s.getName())
                            .present(p)
                            .absent(a)
                            .serviceRate(total == 0 ? 0 : round((double) p / total * 100.0))
                            .build();
                })
                .sorted(Comparator.comparing(SocietyAttendanceRow::getSocietyName))
                .toList();
    }

    public List<CleanerPayrollRow> cleanerPayroll(String month, Long societyId) {
        YearMonth ym = parseMonth(month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        List<Cleaner> cleaners;
        if (societyId != null) {
            cleaners = cleanerRepository.findAllBySocietyId(societyId);
        } else {
            List<Long> scope = scope(null);
            cleaners = scope.isEmpty()
                    ? cleanerRepository.findAll()
                    : cleanerRepository.findAllBySocietyIdIn(scope);
        }

        List<CleanerPayrollRow> rows = new ArrayList<>();
        for (Cleaner c : cleaners) {
            long present = attendanceRepository.countByCleanerIdAndStatusAndDateBetween(
                    c.getId(), AttendanceStatus.PRESENT, start, end);
            long absent = attendanceRepository.countByCleanerIdAndStatusAndDateBetween(
                    c.getId(), AttendanceStatus.ABSENT, start, end);
            long workingDays = present;
            int wage = c.getDailyWage() == null ? 0 : c.getDailyWage();
            long monthlyPayment = workingDays * wage;
            boolean paid = c.getPaidMonths() != null && c.getPaidMonths().contains(month);

            rows.add(CleanerPayrollRow.builder()
                    .cleanerId(c.getId())
                    .cleanerName(c.getName())
                    .present(present)
                    .absent(absent)
                    .workingDays(workingDays)
                    .dailyWage(c.getDailyWage())
                    .monthlyPayment(monthlyPayment)
                    .paid(paid)
                    .build());
        }
        rows.sort(Comparator.comparing(CleanerPayrollRow::getCleanerName));
        return rows;
    }

    private List<Long> scope(Long requestedSocietyId) {
        AuthPrincipal me = currentUser.get();
        if (requestedSocietyId != null) {
            if (!me.canAccessSociety(requestedSocietyId)) {
                throw new BadRequestException("Not allowed for society " + requestedSocietyId);
            }
            return List.of(requestedSocietyId);
        }
        if (me.isSuperAdmin()) return List.of();
        return me.getSocietyIds() == null ? List.of() : me.getSocietyIds();
    }

    private YearMonth parseMonth(String month) {
        try {
            return YearMonth.parse(month, DateTimeFormatter.ofPattern("yyyy-MM"));
        } catch (Exception e) {
            throw new BadRequestException("Invalid month: " + month + " (expected YYYY-MM)");
        }
    }

    private double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
