package com.washtrack.app.controller;

import com.washtrack.app.model.*;
import com.washtrack.app.service.*;
import com.washtrack.app.dto.*;

import com.washtrack.app.dto.AdminDto;
import com.washtrack.app.dto.AdminRequest;
import com.washtrack.app.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admins")
@PreAuthorize("hasRole('SUPER_ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService service;

    @GetMapping
    public ApiResponse<List<AdminDto>> list() {
        return ApiResponse.ok(service.list());
    }

    @GetMapping("/{id}")
    public ApiResponse<AdminDto> get(@PathVariable Long id) {
        return ApiResponse.ok(service.get(id));
    }

    @PostMapping
    public ApiResponse<AdminDto> create(@Valid @RequestBody AdminRequest req) {
        return ApiResponse.ok(service.create(req), "Admin created");
    }

    @PutMapping("/{id}")
    public ApiResponse<AdminDto> update(@PathVariable Long id, @Valid @RequestBody AdminRequest req) {
        return ApiResponse.ok(service.update(id, req), "Admin updated");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.ok(null, "Admin deleted");
    }
}
