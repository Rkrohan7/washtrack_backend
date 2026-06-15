package com.washtrack.app.controller;

import com.washtrack.app.model.*;
import com.washtrack.app.service.*;
import com.washtrack.app.dto.*;

import com.washtrack.app.common.ApiResponse;
import com.washtrack.app.dto.VehicleDto;
import com.washtrack.app.dto.VehicleRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/vehicles")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','COMPANY_ADMIN')")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService service;

    @GetMapping
    public ApiResponse<List<VehicleDto>> list(@RequestParam(required = false) Long customerId,
                                              @RequestParam(required = false) Long societyId) {
        return ApiResponse.ok(service.list(customerId, societyId));
    }

    @GetMapping("/{id}")
    public ApiResponse<VehicleDto> get(@PathVariable Long id) {
        return ApiResponse.ok(service.get(id));
    }

    @PostMapping
    public ApiResponse<VehicleDto> create(@Valid @RequestBody VehicleRequest req) {
        return ApiResponse.ok(service.create(req), "Vehicle created");
    }

    @PutMapping("/{id}")
    public ApiResponse<VehicleDto> update(@PathVariable Long id, @Valid @RequestBody VehicleRequest req) {
        return ApiResponse.ok(service.update(id, req), "Vehicle updated");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.ok(null, "Vehicle deleted");
    }
}
