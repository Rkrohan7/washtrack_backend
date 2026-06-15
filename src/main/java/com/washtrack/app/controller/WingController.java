package com.washtrack.app.controller;

import com.washtrack.app.common.ApiResponse;
import com.washtrack.app.dto.WingDto;
import com.washtrack.app.dto.WingRequest;
import com.washtrack.app.service.WingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/wings")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','COMPANY_ADMIN')")
@RequiredArgsConstructor
public class WingController {

    private final WingService service;

    @GetMapping
    public ApiResponse<List<WingDto>> list(@RequestParam(required = false) Long societyId) {
        return ApiResponse.ok(service.list(societyId));
    }

    @GetMapping("/{id}")
    public ApiResponse<WingDto> get(@PathVariable Long id) {
        return ApiResponse.ok(service.get(id));
    }

    @PostMapping
    public ApiResponse<WingDto> create(@Valid @RequestBody WingRequest req) {
        return ApiResponse.ok(service.create(req), "Wing created");
    }

    @PutMapping("/{id}")
    public ApiResponse<WingDto> update(@PathVariable Long id, @Valid @RequestBody WingRequest req) {
        return ApiResponse.ok(service.update(id, req), "Wing updated");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.ok(null, "Wing deleted");
    }
}
