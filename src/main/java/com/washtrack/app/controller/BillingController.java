package com.washtrack.app.controller;

import com.washtrack.app.model.*;
import com.washtrack.app.service.*;
import com.washtrack.app.dto.*;

import com.washtrack.app.dto.AdjustmentRequest;
import com.washtrack.app.dto.BillDto;
import com.washtrack.app.dto.GenerateBillsRequest;
import com.washtrack.app.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bills")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','COMPANY_ADMIN')")
@RequiredArgsConstructor
public class BillingController {

    private final BillingService service;

    @GetMapping
    public ApiResponse<List<BillDto>> list(@RequestParam(required = false) Long societyId,
                                           @RequestParam(required = false) String month,
                                           @RequestParam(required = false) Long customerId) {
        return ApiResponse.ok(service.list(societyId, month, customerId));
    }

    @GetMapping("/{id}")
    public ApiResponse<BillDto> get(@PathVariable Long id) {
        return ApiResponse.ok(service.get(id));
    }

    @PostMapping("/generate")
    public ApiResponse<List<BillDto>> generate(@Valid @RequestBody GenerateBillsRequest req) {
        return ApiResponse.ok(service.generate(req), "Bills generated");
    }

    @PatchMapping("/{id}/adjustment")
    public ApiResponse<BillDto> adjust(@PathVariable Long id, @Valid @RequestBody AdjustmentRequest req) {
        return ApiResponse.ok(service.adjust(id, req), "Adjustment applied");
    }

    @PostMapping("/{id}/mark-delivered")
    public ApiResponse<BillDto> markDelivered(@PathVariable Long id) {
        return ApiResponse.ok(service.markDelivered(id), "Bill marked as delivered");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.ok(null, "Bill deleted");
    }
}
