package com.washtrack.app.service;

import com.washtrack.app.common.enums.ApprovalStatus;
import com.washtrack.app.common.enums.AttendanceStatus;
import com.washtrack.app.common.enums.KycStatus;
import com.washtrack.app.common.enums.SubscriptionStatus;
import com.washtrack.app.dto.DashboardDto;
import com.washtrack.app.model.Company;
import com.washtrack.app.repository.*;
import com.washtrack.app.security.AuthPrincipal;
import com.washtrack.app.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final CompanyRepository companyRepository;
    private final SocietyRepository societyRepository;
    private final CustomerRepository customerRepository;
    private final CleanerRepository cleanerRepository;
    private final VehicleRepository vehicleRepository;
    private final CustomerSubscriptionRepository subscriptionRepository;
    private final ServiceRequestRepository serviceRequestRepository;
    private final SocietyRequestRepository societyRequestRepository;
    private final AttendanceRepository attendanceRepository;
    private final BillRepository billRepository;
    private final CurrentUser currentUser;

    public DashboardDto getCompanyDashboard(Long companyId) {
        AuthPrincipal me = currentUser.get();
        Long effectiveCompanyId = companyId != null ? companyId : me.getCompanyId();

        if (effectiveCompanyId == null) {
            return DashboardDto.builder().build();
        }

        Company company = companyRepository.findById(effectiveCompanyId).orElse(null);
        if (company == null) {
            return DashboardDto.builder().build();
        }

        LocalDate today = LocalDate.now();
        String currentMonth = YearMonth.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));

        return DashboardDto.builder()
                .companyId(company.getId())
                .companyName(company.getName())
                .totalSocieties(societyRepository.countByCompanyId(effectiveCompanyId))
                .totalCustomers(customerRepository.countByCompanyId(effectiveCompanyId))
                .totalCleaners(cleanerRepository.countByCompanyId(effectiveCompanyId))
                .totalVehicles(vehicleRepository.countByCompanyId(effectiveCompanyId))
                .activeSubscriptions(subscriptionRepository.countByCompanyIdAndStatus(effectiveCompanyId, SubscriptionStatus.ACTIVE))
                .pendingKycApprovals((long) customerRepository.findAllByCompanyIdAndKycStatus(effectiveCompanyId, KycStatus.SUBMITTED).size())
                .pendingServiceRequests(serviceRequestRepository.countByCompanyIdAndStatus(effectiveCompanyId, ApprovalStatus.PENDING))
                .pendingSocietyRequests(societyRequestRepository.countByCompanyIdAndStatus(effectiveCompanyId, ApprovalStatus.PENDING))
                .washesToday(attendanceRepository.countByCompanyIdAndStatusAndDate(effectiveCompanyId, AttendanceStatus.PRESENT, today))
                .missedToday(attendanceRepository.countByCompanyIdAndStatusAndDate(effectiveCompanyId, AttendanceStatus.ABSENT, today))
                .revenueThisMonth(billRepository.sumAmountPaidByCompanyIdAndMonth(effectiveCompanyId, currentMonth))
                .outstandingAmount(billRepository.sumOutstandingByCompanyId(effectiveCompanyId))
                .build();
    }

    public DashboardDto getSuperAdminDashboard() {
        LocalDate today = LocalDate.now();
        String currentMonth = YearMonth.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));

        long totalCompanies = companyRepository.count();
        long totalCustomers = customerRepository.count();
        long totalCleaners = cleanerRepository.count();
        long totalVehicles = vehicleRepository.count();

        // Calculate totals across all companies
        BigDecimal totalRevenue = BigDecimal.ZERO;
        BigDecimal totalOutstanding = BigDecimal.ZERO;
        long totalWashesToday = 0;

        for (Company company : companyRepository.findAll()) {
            BigDecimal revenue = billRepository.sumAmountPaidByCompanyIdAndMonth(company.getId(), currentMonth);
            if (revenue != null) totalRevenue = totalRevenue.add(revenue);

            BigDecimal outstanding = billRepository.sumOutstandingByCompanyId(company.getId());
            if (outstanding != null) totalOutstanding = totalOutstanding.add(outstanding);

            totalWashesToday += attendanceRepository.countByCompanyIdAndStatusAndDate(company.getId(), AttendanceStatus.PRESENT, today);
        }

        return DashboardDto.builder()
                .totalSocieties((long) societyRepository.findAll().size())
                .totalCustomers(totalCustomers)
                .totalCleaners(totalCleaners)
                .totalVehicles(totalVehicles)
                .washesToday(totalWashesToday)
                .revenueThisMonth(totalRevenue)
                .outstandingAmount(totalOutstanding)
                .build();
    }
}
