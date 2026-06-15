package com.washtrack.app.controller;

import com.washtrack.app.common.ApiResponse;
import com.washtrack.app.dto.PlanDto;
import com.washtrack.app.dto.PlanPricingDto;
import com.washtrack.app.dto.PlanPricingRequest;
import com.washtrack.app.dto.PlanRequest;
import com.washtrack.app.service.PlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/plans")
@RequiredArgsConstructor
public class PlanController {

    private final PlanService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMPANY_ADMIN')")
    public ApiResponse<List<PlanDto>> list(@RequestParam(required = false) Long companyId) {
        return ApiResponse.ok(service.list(companyId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMPANY_ADMIN','CUSTOMER')")
    public ApiResponse<PlanDto> get(@PathVariable Long id) {
        return ApiResponse.ok(service.get(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMPANY_ADMIN')")
    public ApiResponse<PlanDto> create(@Valid @RequestBody PlanRequest req) {
        return ApiResponse.ok(service.create(req), "Plan created");
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMPANY_ADMIN')")
    public ApiResponse<PlanDto> update(@PathVariable Long id, @Valid @RequestBody PlanRequest req) {
        return ApiResponse.ok(service.update(id, req), "Plan updated");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.ok(null, "Plan deleted");
    }

    @PostMapping("/{id}/pricing")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMPANY_ADMIN')")
    public ApiResponse<PlanPricingDto> setPricing(@PathVariable Long id, @Valid @RequestBody PlanPricingRequest req) {
        req.setPlanId(id);
        return ApiResponse.ok(service.setPricing(req), "Pricing set");
    }

    @GetMapping("/{id}/pricing")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMPANY_ADMIN')")
    public ApiResponse<List<PlanPricingDto>> getPricing(@PathVariable Long id) {
        return ApiResponse.ok(service.getPricing(id));
    }

    @GetMapping("/available")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMPANY_ADMIN','CUSTOMER')")
    public ApiResponse<List<PlanDto>> getAvailablePlans(@RequestParam Long societyId) {
        return ApiResponse.ok(service.getAvailablePlans(societyId));
    }
}
