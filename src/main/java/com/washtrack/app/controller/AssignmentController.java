package com.washtrack.app.controller;

import com.washtrack.app.model.*;
import com.washtrack.app.service.*;
import com.washtrack.app.dto.*;

import com.washtrack.app.dto.AssignmentDto;
import com.washtrack.app.dto.AssignmentRequest;
import com.washtrack.app.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/assignments")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','COMPANY_ADMIN')")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService service;

    @GetMapping
    public ApiResponse<List<AssignmentDto>> list(@RequestParam(required = false) Long societyId,
                                                 @RequestParam(required = false) Long cleanerId) {
        return ApiResponse.ok(service.list(societyId, cleanerId));
    }

    @GetMapping("/{id}")
    public ApiResponse<AssignmentDto> get(@PathVariable Long id) {
        return ApiResponse.ok(service.get(id));
    }

    @PostMapping
    public ApiResponse<AssignmentDto> create(@Valid @RequestBody AssignmentRequest req) {
        return ApiResponse.ok(service.create(req), "Assignment created");
    }

    @PutMapping("/{id}")
    public ApiResponse<AssignmentDto> update(@PathVariable Long id, @Valid @RequestBody AssignmentRequest req) {
        return ApiResponse.ok(service.update(id, req), "Assignment updated");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ApiResponse.ok(null, "Assignment deleted");
    }
}
