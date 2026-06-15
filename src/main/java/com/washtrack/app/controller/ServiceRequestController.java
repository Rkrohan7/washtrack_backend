package com.washtrack.app.controller;

import com.washtrack.app.common.ApiResponse;
import com.washtrack.app.common.enums.ApprovalStatus;
import com.washtrack.app.dto.ServiceRequestApprovalRequest;
import com.washtrack.app.dto.ServiceRequestDto;
import com.washtrack.app.dto.ServiceRequestRequest;
import com.washtrack.app.security.CurrentUser;
import com.washtrack.app.service.ServiceRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/service-requests")
@RequiredArgsConstructor
public class ServiceRequestController {

    private final ServiceRequestService service;
    private final CurrentUser currentUser;

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMPANY_ADMIN')")
    public ApiResponse<List<ServiceRequestDto>> list(
            @RequestParam(required = false) Long companyId,
            @RequestParam(required = false) ApprovalStatus status) {
        return ApiResponse.ok(service.list(companyId, status));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMPANY_ADMIN','CUSTOMER')")
    public ApiResponse<ServiceRequestDto> get(@PathVariable Long id) {
        return ApiResponse.ok(service.get(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMPANY_ADMIN','CUSTOMER')")
    public ApiResponse<ServiceRequestDto> create(@Valid @RequestBody ServiceRequestRequest req) {
        // For customer, use their own ID; for admin, they must specify in the request
        Long customerId = currentUser.id();
        return ApiResponse.ok(service.create(req, customerId), "Service request created");
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMPANY_ADMIN')")
    public ApiResponse<ServiceRequestDto> approve(
            @PathVariable Long id,
            @Valid @RequestBody ServiceRequestApprovalRequest req) {
        return ApiResponse.ok(service.approve(id, req), "Service request processed");
    }
}
