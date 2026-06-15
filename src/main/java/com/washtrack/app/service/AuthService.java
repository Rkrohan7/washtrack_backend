package com.washtrack.app.service;
import com.washtrack.app.dto.*;
import com.washtrack.app.repository.*;

import com.washtrack.app.model.*;

import com.washtrack.app.model.Admin;
import com.washtrack.app.model.Company;
import com.washtrack.app.repository.AdminRepository;
import com.washtrack.app.repository.CompanyRepository;
import com.washtrack.app.dto.AdminDto;
import com.washtrack.app.dto.CompanySignupRequest;
import com.washtrack.app.dto.LoginRequest;
import com.washtrack.app.dto.LoginResponse;
import com.washtrack.app.common.enums.Status;
import com.washtrack.app.common.enums.SubscriptionPlan;
import com.washtrack.app.common.enums.UserRole;
import com.washtrack.app.common.exception.ConflictException;
import com.washtrack.app.common.exception.UnauthorizedException;
import com.washtrack.app.security.AuthPrincipal;
import com.washtrack.app.security.CurrentUser;
import com.washtrack.app.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AdminRepository adminRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CurrentUser currentUser;

    @Transactional
    public LoginResponse login(LoginRequest req) {
        Admin admin = adminRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (admin.getStatus() != Status.ACTIVE) {
            throw new UnauthorizedException("Account is inactive");
        }
        if (!passwordEncoder.matches(req.getPassword(), admin.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        admin.setLastLoginAt(Instant.now());
        adminRepository.save(admin);

        Map<String, Object> claims = new HashMap<>();
        claims.put("uid", admin.getId());
        claims.put("role", admin.getRole().name());
        claims.put("companyId", admin.getCompany() != null ? admin.getCompany().getId() : null);
        claims.put("societyIds", admin.getSocietyIds() == null ? List.of() : admin.getSocietyIds());

        String token = jwtService.generateToken(admin.getEmail(), claims);

        return LoginResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresInMs(jwtService.getExpirationMs())
                .user(AdminDto.from(admin))
                .build();
    }

    public AdminDto me() {
        AuthPrincipal me = currentUser.get();
        Admin admin = adminRepository.findById(me.getUserId())
                .orElseThrow(() -> new UnauthorizedException("Account not found"));
        return AdminDto.from(admin);
    }

    @Transactional
    public LoginResponse signup(CompanySignupRequest req) {
        // Validate uniqueness
        if (companyRepository.existsByCode(req.getCompanyCode())) {
            throw new ConflictException("Company code already exists");
        }
        if (adminRepository.existsByEmail(req.getAdminEmail())) {
            throw new ConflictException("Email already registered");
        }

        // Create Company
        Company company = Company.builder()
                .name(req.getCompanyName())
                .code(req.getCompanyCode().toLowerCase().trim())
                .address(req.getAddress())
                .city(req.getCity())
                .state(req.getState())
                .pincode(req.getPincode())
                .phone(req.getCompanyPhone())
                .email(req.getCompanyEmail())
                .gstNumber(req.getGstNumber())
                .plan(SubscriptionPlan.FREE)
                .status(Status.ACTIVE)
                .build();
        company = companyRepository.save(company);

        // Create Admin
        Admin admin = Admin.builder()
                .company(company)
                .name(req.getAdminName())
                .email(req.getAdminEmail().toLowerCase().trim())
                .phone(req.getAdminPhone())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .role(UserRole.COMPANY_ADMIN)
                .status(Status.ACTIVE)
                .societyIds(new HashSet<>())
                .lastLoginAt(Instant.now())
                .build();
        admin = adminRepository.save(admin);

        // Generate JWT
        Map<String, Object> claims = new HashMap<>();
        claims.put("uid", admin.getId());
        claims.put("role", admin.getRole().name());
        claims.put("companyId", company.getId());
        claims.put("societyIds", List.of());

        String token = jwtService.generateToken(admin.getEmail(), claims);

        return LoginResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresInMs(jwtService.getExpirationMs())
                .user(AdminDto.from(admin))
                .build();
    }
}
