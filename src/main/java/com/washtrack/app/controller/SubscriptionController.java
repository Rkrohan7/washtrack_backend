package com.washtrack.app.controller;

import com.washtrack.app.common.ApiResponse;
import com.washtrack.app.dto.CustomerSubscriptionDto;
import com.washtrack.app.dto.SubscriptionRequest;
import com.washtrack.app.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMPANY_ADMIN')")
    public ApiResponse<List<CustomerSubscriptionDto>> list(
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Long vehicleId,
            @RequestParam(required = false) Long companyId) {
        return ApiResponse.ok(service.list(customerId, vehicleId, companyId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMPANY_ADMIN','CUSTOMER')")
    public ApiResponse<CustomerSubscriptionDto> get(@PathVariable Long id) {
        return ApiResponse.ok(service.get(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMPANY_ADMIN')")
    public ApiResponse<CustomerSubscriptionDto> create(@Valid @RequestBody SubscriptionRequest req) {
        return ApiResponse.ok(service.create(req), "Subscription created");
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMPANY_ADMIN')")
    public ApiResponse<CustomerSubscriptionDto> cancel(@PathVariable Long id) {
        return ApiResponse.ok(service.cancel(id), "Subscription cancelled");
    }

    @PostMapping("/{id}/pause")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMPANY_ADMIN')")
    public ApiResponse<CustomerSubscriptionDto> pause(@PathVariable Long id) {
        return ApiResponse.ok(service.pause(id), "Subscription paused");
    }

    @PostMapping("/{id}/resume")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','COMPANY_ADMIN')")
    public ApiResponse<CustomerSubscriptionDto> resume(@PathVariable Long id) {
        return ApiResponse.ok(service.resume(id), "Subscription resumed");
    }
}
