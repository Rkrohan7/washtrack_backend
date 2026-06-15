package com.washtrack.app.service;
import com.washtrack.app.dto.*;
import com.washtrack.app.repository.*;

import com.washtrack.app.model.*;

import com.washtrack.app.dto.AdminDto;
import com.washtrack.app.dto.AdminRequest;
import com.washtrack.app.common.enums.UserRole;
import com.washtrack.app.common.exception.BadRequestException;
import com.washtrack.app.common.exception.ConflictException;
import com.washtrack.app.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final AdminRepository repository;
    private final PasswordEncoder passwordEncoder;

    public List<AdminDto> list() {
        return repository.findAll().stream().map(AdminDto::from).toList();
    }

    public AdminDto get(Long id) {
        return AdminDto.from(repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Admin", id.toString())));
    }

    @Transactional
    public AdminDto create(AdminRequest req) {
        if (repository.existsByEmail(req.getEmail())) {
            throw new ConflictException("Email already exists: " + req.getEmail());
        }
        if (req.getPassword() == null || req.getPassword().isBlank()) {
            throw new BadRequestException("Password is required");
        }
        if (req.getRole() != UserRole.COMPANY_ADMIN && req.getRole() != UserRole.SUPER_ADMIN) {
            throw new BadRequestException("Admin role must be COMPANY_ADMIN or SUPER_ADMIN");
        }
        Admin a = Admin.builder()
                .name(req.getName())
                .email(req.getEmail())
                .phone(req.getPhone())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .role(req.getRole())
                .status(req.getStatus())
                .photoUrl(req.getPhotoUrl())
                .societyIds(req.getSocietyIds() == null ? new HashSet<>() : new HashSet<>(req.getSocietyIds()))
                .build();
        return AdminDto.from(repository.save(a));
    }

    @Transactional
    public AdminDto update(Long id, AdminRequest req) {
        Admin a = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Admin", id.toString()));
        if (!a.getEmail().equals(req.getEmail()) && repository.existsByEmail(req.getEmail())) {
            throw new ConflictException("Email already exists: " + req.getEmail());
        }
        a.setName(req.getName());
        a.setEmail(req.getEmail());
        a.setPhone(req.getPhone());
        a.setRole(req.getRole());
        a.setStatus(req.getStatus());
        if (req.getPhotoUrl() != null) a.setPhotoUrl(req.getPhotoUrl());
        if (req.getPassword() != null && !req.getPassword().isBlank()) {
            a.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        }
        a.setSocietyIds(req.getSocietyIds() == null ? new HashSet<>() : new HashSet<>(req.getSocietyIds()));
        return AdminDto.from(repository.save(a));
    }

    @Transactional
    public void delete(Long id) {
        Admin a = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Admin", id.toString()));
        repository.delete(a);
    }
}
