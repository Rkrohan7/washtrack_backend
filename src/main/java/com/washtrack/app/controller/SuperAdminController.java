package com.washtrack.app.controller;

import com.washtrack.app.common.ApiResponse;
import com.washtrack.app.dto.*;
import com.washtrack.app.service.CompanyService;
import com.washtrack.app.service.DashboardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/super-admin")
@PreAuthorize("hasRole('SUPER_ADMIN')")
@RequiredArgsConstructor
public class SuperAdminController {

    private final CompanyService companyService;
    private final DashboardService dashboardService;

    @GetMapping("/dashboard")
    public ApiResponse<DashboardDto> dashboard() {
        return ApiResponse.ok(dashboardService.getSuperAdminDashboard());
    }

    @GetMapping("/companies")
    public ApiResponse<List<CompanyDto>> listCompanies() {
        return ApiResponse.ok(companyService.list());
    }

    @GetMapping("/companies/{id}")
    public ApiResponse<CompanyDto> getCompany(@PathVariable Long id) {
        return ApiResponse.ok(companyService.get(id));
    }

    @PostMapping("/companies")
    public ApiResponse<CompanyDto> createCompany(@Valid @RequestBody CompanyRequest req) {
        return ApiResponse.ok(companyService.create(req), "Company created");
    }

    @PutMapping("/companies/{id}")
    public ApiResponse<CompanyDto> updateCompany(@PathVariable Long id, @Valid @RequestBody CompanyRequest req) {
        return ApiResponse.ok(companyService.update(id, req), "Company updated");
    }

    @DeleteMapping("/companies/{id}")
    public ApiResponse<Void> deleteCompany(@PathVariable Long id) {
        companyService.delete(id);
        return ApiResponse.ok(null, "Company deleted");
    }

    @PostMapping("/companies/{id}/admin")
    public ApiResponse<AdminDto> createCompanyAdmin(@PathVariable Long id, @Valid @RequestBody CompanyAdminRequest req) {
        return ApiResponse.ok(companyService.createCompanyAdmin(id, req), "Company admin created");
    }
}
