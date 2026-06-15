package com.washtrack.app.controller;

import com.washtrack.app.model.*;
import com.washtrack.app.service.*;
import com.washtrack.app.dto.*;

import com.washtrack.app.dto.CleanerDto;
import com.washtrack.app.dto.CleanerRequest;
import com.washtrack.app.dto.PayrollUpdateRequest;
import com.washtrack.app.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cleaners")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','COMPANY_ADMIN')")
@RequiredArgsConstructor
public class CleanerController {

    private final CleanerService service;

    @GetMapping
    public ApiResponse<List<CleanerDto>> list(@RequestParam(required = false) Long societyId) {
        return ApiResponse.ok(service.list(societyId));
    }

    @GetMapping("/{id}")
    public ApiResponse<CleanerDto> get(@PathVariable Long id) {
        return ApiResponse.ok(service.get(id));
    }

    @PostMapping
    public ApiResponse<CleanerDto> create(@Valid @RequestBody CleanerRequest req) {
        return ApiResponse.ok(service.create(req), "Cleaner created");
    }

    @PutMapping("/{id}")
    public ApiResponse<CleanerDto> update(@PathVariable Long id, @Valid @RequestBody CleanerRequest req) {
        return ApiResponse.ok(service.update(id, req), "Cleaner updated");
    }

    @PatchMapping("/{id}/payroll")
    public ApiResponse<CleanerDto> updatePayroll(@PathVariable Long id,
                                                 @Valid @RequestBody PayrollUpdateRequest req) {
        return ApiResponse.ok(service.updatePayroll(id, req), "Payroll updated");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.ok(null, "Cleaner deleted");
    }
}
