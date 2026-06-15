package com.washtrack.app.controller;

import com.washtrack.app.model.*;
import com.washtrack.app.service.*;
import com.washtrack.app.dto.*;

import com.washtrack.app.dto.AdminDto;
import com.washtrack.app.dto.CompanySignupRequest;
import com.washtrack.app.dto.LoginRequest;
import com.washtrack.app.dto.LoginResponse;
import com.washtrack.app.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService service;

    @PostMapping("/signup")
    public ApiResponse<LoginResponse> signup(@Valid @RequestBody CompanySignupRequest req) {
        return ApiResponse.ok(service.signup(req), "Company registered successfully");
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        return ApiResponse.ok(service.login(req), "Login successful");
    }

    @GetMapping("/me")
    public ApiResponse<AdminDto> me() {
        return ApiResponse.ok(service.me());
    }
}
