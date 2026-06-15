package com.washtrack.app.service;
import com.washtrack.app.dto.*;
import com.washtrack.app.repository.*;

import com.washtrack.app.model.*;

import com.washtrack.app.dto.CleanerDto;
import com.washtrack.app.dto.CleanerRequest;
import com.washtrack.app.dto.PayrollUpdateRequest;
import com.washtrack.app.common.enums.VerificationStatus;
import com.washtrack.app.common.exception.BadRequestException;
import com.washtrack.app.common.exception.ResourceNotFoundException;
import com.washtrack.app.security.AuthPrincipal;
import com.washtrack.app.security.CurrentUser;
import com.washtrack.app.service.SocietyService;
import com.washtrack.app.service.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CleanerService {

    private final CleanerRepository repository;
    private final CompanyRepository companyRepository;
    private final SocietyService societyService;
    private final CurrentUser currentUser;
    private final StorageService storageService;

    public List<CleanerDto> list(Long societyId) {
        AuthPrincipal me = currentUser.get();
        List<Cleaner> all;
        if (societyId != null) {
            societyService.findAuthorized(societyId);
            all = repository.findAllBySocietyId(societyId);
        } else if (me.isSuperAdmin()) {
            all = repository.findAll();
        } else if (me.getCompanyId() != null) {
            // COMPANY_ADMIN: return all cleaners of their company
            all = repository.findAllByCompanyId(me.getCompanyId());
        } else if (me.getSocietyIds() != null && !me.getSocietyIds().isEmpty()) {
            all = repository.findAllBySocietyIdIn(me.getSocietyIds());
        } else {
            all = List.of();
        }
        return all.stream()
                .sorted(Comparator.comparing(Cleaner::getName))
                .map(CleanerDto::from)
                .toList();
    }

    public CleanerDto get(Long id) {
        return CleanerDto.from(findAuthorized(id));
    }

    @Transactional
    public CleanerDto create(CleanerRequest req) {
        validateSocietyAccess(req.getSocietyIds());
        AuthPrincipal me = currentUser.get();
        Company company = companyRepository.findById(me.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company", me.getCompanyId().toString()));
        Cleaner c = Cleaner.builder()
                .company(company)
                .name(req.getName())
                .phone(req.getPhone())
                .email(req.getEmail())
                .address(req.getAddress())
                .status(req.getStatus())
                .verified(req.getVerified() == null ? VerificationStatus.PENDING : req.getVerified())
                .photoUrl(req.getPhotoUrl())
                .photoPath(req.getPhotoPath())
                .aadharUrl(req.getAadharUrl())
                .aadharPath(req.getAadharPath())
                .dailyWage(req.getDailyWage())
                .joinedAt(req.getJoinedAt())
                .societyIds(new HashSet<>(req.getSocietyIds()))
                .paidMonths(new HashSet<>())
                .build();
        return CleanerDto.from(repository.save(c));
    }

    @Transactional
    public CleanerDto update(Long id, CleanerRequest req) {
        Cleaner c = findAuthorized(id);
        validateSocietyAccess(req.getSocietyIds());
        c.setName(req.getName());
        c.setPhone(req.getPhone());
        c.setEmail(req.getEmail());
        c.setAddress(req.getAddress());
        c.setStatus(req.getStatus());
        if (req.getVerified() != null) c.setVerified(req.getVerified());
        if (req.getDailyWage() != null) c.setDailyWage(req.getDailyWage());
        if (req.getJoinedAt() != null) c.setJoinedAt(req.getJoinedAt());

        replaceFile(c, req, "photo");
        replaceFile(c, req, "aadhar");

        c.setSocietyIds(new HashSet<>(req.getSocietyIds()));
        return CleanerDto.from(repository.save(c));
    }

    @Transactional
    public CleanerDto updatePayroll(Long id, PayrollUpdateRequest req) {
        Cleaner c = findAuthorized(id);
        if (c.getPaidMonths() == null) c.setPaidMonths(new HashSet<>());
        if (Boolean.TRUE.equals(req.getPaid())) {
            c.getPaidMonths().add(req.getMonth());
        } else {
            c.getPaidMonths().remove(req.getMonth());
        }
        return CleanerDto.from(repository.save(c));
    }

    @Transactional
    public void delete(Long id) {
        Cleaner c = findAuthorized(id);
        if (StringUtils.hasText(c.getPhotoPath())) storageService.delete(c.getPhotoPath());
        if (StringUtils.hasText(c.getAadharPath())) storageService.delete(c.getAadharPath());
        repository.delete(c);
    }

    public Cleaner findAuthorized(Long id) {
        Cleaner c = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cleaner", id.toString()));
        AuthPrincipal me = currentUser.get();
        // SUPER_ADMIN can access all
        if (me.isSuperAdmin()) {
            return c;
        }
        // COMPANY_ADMIN can access cleaners of their company
        if (me.isCompanyAdmin() && me.getCompanyId() != null
                && c.getCompany() != null && me.getCompanyId().equals(c.getCompany().getId())) {
            return c;
        }
        // Others check societyIds overlap
        boolean overlap = c.getSocietyIds() != null && c.getSocietyIds().stream()
                .anyMatch(sid -> me.getSocietyIds() != null && me.getSocietyIds().contains(sid));
        if (overlap) {
            return c;
        }
        throw new ResourceNotFoundException("Cleaner", id.toString());
    }

    private void validateSocietyAccess(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BadRequestException("At least one society is required");
        }
        ids.forEach(societyService::findAuthorized);
    }

    private void replaceFile(Cleaner c, CleanerRequest req, String kind) {
        boolean isPhoto = "photo".equals(kind);
        String newUrl = isPhoto ? req.getPhotoUrl() : req.getAadharUrl();
        String newPath = isPhoto ? req.getPhotoPath() : req.getAadharPath();
        String oldUrl = isPhoto ? c.getPhotoUrl() : c.getAadharUrl();
        String oldPath = isPhoto ? c.getPhotoPath() : c.getAadharPath();

        if (newUrl != null && !newUrl.equals(oldUrl)) {
            if (StringUtils.hasText(oldPath)) storageService.delete(oldPath);
            if (isPhoto) {
                c.setPhotoUrl(newUrl);
                c.setPhotoPath(newPath);
            } else {
                c.setAadharUrl(newUrl);
                c.setAadharPath(newPath);
            }
        }
    }
}
