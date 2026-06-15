package com.washtrack.app.service;

import com.washtrack.app.common.enums.Status;
import com.washtrack.app.common.enums.SubscriptionPlan;
import com.washtrack.app.common.enums.UserRole;
import com.washtrack.app.common.exception.ConflictException;
import com.washtrack.app.common.exception.ResourceNotFoundException;
import com.washtrack.app.dto.CompanyAdminRequest;
import com.washtrack.app.dto.CompanyDto;
import com.washtrack.app.dto.CompanyRequest;
import com.washtrack.app.dto.AdminDto;
import com.washtrack.app.model.Admin;
import com.washtrack.app.model.Company;
import com.washtrack.app.repository.*;
import com.washtrack.app.security.AuthPrincipal;
import com.washtrack.app.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final AdminRepository adminRepository;
    private final SocietyRepository societyRepository;
    private final CustomerRepository customerRepository;
    private final CleanerRepository cleanerRepository;
    private final VehicleRepository vehicleRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUser currentUser;

    public List<CompanyDto> list() {
        AuthPrincipal me = currentUser.get();
        List<Company> all;
        if (me.isSuperAdmin()) {
            all = companyRepository.findAll();
        } else if (me.getCompanyId() != null) {
            all = companyRepository.findAllByIdIn(List.of(me.getCompanyId()));
        } else {
            all = List.of();
        }
        return all.stream()
                .map(c -> CompanyDto.from(c,
                        (int) societyRepository.countByCompanyId(c.getId()),
                        (int) customerRepository.countByCompanyId(c.getId()),
                        (int) cleanerRepository.countByCompanyId(c.getId()),
                        (int) vehicleRepository.countByCompanyId(c.getId())))
                .toList();
    }

    public CompanyDto get(Long id) {
        Company c = findAuthorized(id);
        return CompanyDto.from(c,
                (int) societyRepository.countByCompanyId(c.getId()),
                (int) customerRepository.countByCompanyId(c.getId()),
                (int) cleanerRepository.countByCompanyId(c.getId()),
                (int) vehicleRepository.countByCompanyId(c.getId()));
    }

    @Transactional
    public CompanyDto create(CompanyRequest req) {
        if (companyRepository.existsByCode(req.getCode())) {
            throw new ConflictException("Company code already exists: " + req.getCode());
        }
        Company c = Company.builder()
                .name(req.getName())
                .code(req.getCode())
                .address(req.getAddress())
                .city(req.getCity())
                .state(req.getState())
                .pincode(req.getPincode())
                .phone(req.getPhone())
                .email(req.getEmail())
                .gstNumber(req.getGstNumber())
                .logoUrl(req.getLogoUrl())
                .plan(req.getPlan() != null ? req.getPlan() : SubscriptionPlan.FREE)
                .planStartDate(req.getPlanStartDate())
                .planEndDate(req.getPlanEndDate())
                .maxSocieties(req.getMaxSocieties())
                .maxCustomers(req.getMaxCustomers())
                .maxCleaners(req.getMaxCleaners())
                .status(req.getStatus() != null ? req.getStatus() : Status.ACTIVE)
                .build();
        return CompanyDto.from(companyRepository.save(c));
    }

    @Transactional
    public CompanyDto update(Long id, CompanyRequest req) {
        Company c = findAuthorized(id);
        if (!c.getCode().equals(req.getCode()) && companyRepository.existsByCode(req.getCode())) {
            throw new ConflictException("Company code already exists: " + req.getCode());
        }
        c.setName(req.getName());
        c.setCode(req.getCode());
        c.setAddress(req.getAddress());
        c.setCity(req.getCity());
        c.setState(req.getState());
        c.setPincode(req.getPincode());
        c.setPhone(req.getPhone());
        c.setEmail(req.getEmail());
        c.setGstNumber(req.getGstNumber());
        if (req.getLogoUrl() != null) c.setLogoUrl(req.getLogoUrl());
        if (req.getPlan() != null) c.setPlan(req.getPlan());
        if (req.getPlanStartDate() != null) c.setPlanStartDate(req.getPlanStartDate());
        if (req.getPlanEndDate() != null) c.setPlanEndDate(req.getPlanEndDate());
        if (req.getMaxSocieties() != null) c.setMaxSocieties(req.getMaxSocieties());
        if (req.getMaxCustomers() != null) c.setMaxCustomers(req.getMaxCustomers());
        if (req.getMaxCleaners() != null) c.setMaxCleaners(req.getMaxCleaners());
        if (req.getStatus() != null) c.setStatus(req.getStatus());
        return CompanyDto.from(companyRepository.save(c));
    }

    @Transactional
    public void delete(Long id) {
        Company c = findAuthorized(id);
        companyRepository.delete(c);
    }

    @Transactional
    public AdminDto createCompanyAdmin(Long companyId, CompanyAdminRequest req) {
        Company company = findAuthorized(companyId);
        if (adminRepository.existsByEmail(req.getEmail())) {
            throw new ConflictException("Email already exists: " + req.getEmail());
        }
        Admin admin = Admin.builder()
                .company(company)
                .name(req.getName())
                .email(req.getEmail())
                .phone(req.getPhone())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .role(UserRole.COMPANY_ADMIN)
                .status(Status.ACTIVE)
                .photoUrl(req.getPhotoUrl())
                .societyIds(req.getSocietyIds() != null ? new HashSet<>(req.getSocietyIds()) : new HashSet<>())
                .build();
        return AdminDto.from(adminRepository.save(admin));
    }

    public Company findAuthorized(Long id) {
        Company c = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company", id.toString()));
        AuthPrincipal me = currentUser.get();
        if (!me.canAccessCompany(id)) {
            throw new ResourceNotFoundException("Company", id.toString());
        }
        return c;
    }
}
