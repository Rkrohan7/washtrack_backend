package com.washtrack.app.controller;

import com.washtrack.app.model.*;
import com.washtrack.app.service.*;
import com.washtrack.app.dto.*;

import com.washtrack.app.common.ApiResponse;
import com.washtrack.app.dto.PaymentDto;
import com.washtrack.app.dto.PaymentRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payments")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','COMPANY_ADMIN')")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService service;

    @GetMapping
    public ApiResponse<List<PaymentDto>> list(@RequestParam(required = false) Long billId,
                                              @RequestParam(required = false) Long societyId) {
        return ApiResponse.ok(service.list(billId, societyId));
    }

    @GetMapping("/{id}")
    public ApiResponse<PaymentDto> get(@PathVariable Long id) {
        return ApiResponse.ok(service.get(id));
    }

    @PostMapping
    public ApiResponse<PaymentDto> create(@Valid @RequestBody PaymentRequest req) {
        return ApiResponse.ok(service.create(req), "Payment recorded");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.ok(null, "Payment deleted");
    }
}
