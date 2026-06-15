package com.washtrack.app.service;
import com.washtrack.app.dto.*;
import com.washtrack.app.repository.*;

import com.washtrack.app.model.*;

import com.washtrack.app.dto.AttendanceDto;
import com.washtrack.app.dto.AttendanceRequest;
import com.washtrack.app.model.Cleaner;
import com.washtrack.app.service.CleanerService;
import com.washtrack.app.common.enums.AttendanceStatus;
import com.washtrack.app.common.exception.BadRequestException;
import com.washtrack.app.common.exception.ResourceNotFoundException;
import com.washtrack.app.security.AuthPrincipal;
import com.washtrack.app.security.CurrentUser;
import com.washtrack.app.service.StorageService;
import com.washtrack.app.model.Vehicle;
import com.washtrack.app.service.VehicleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRepository repository;
    private final VehicleService vehicleService;
    private final CleanerService cleanerService;
    private final CurrentUser currentUser;
    private final StorageService storageService;

    public List<AttendanceDto> list(LocalDate date, Long societyId) {
        LocalDate target = date != null ? date : LocalDate.now();
        AuthPrincipal me = currentUser.get();
        List<Attendance> all;
        if (societyId != null) {
            all = repository.findAllBySocietyIdAndDate(societyId, target);
        } else if (me.isSuperAdmin()) {
            all = repository.findAllByDate(target);
        } else if (me.getCompanyId() != null) {
            // COMPANY_ADMIN: return all attendance of their company
            all = repository.findAllByCompanyIdAndDate(me.getCompanyId(), target);
        } else if (me.getSocietyIds() != null && !me.getSocietyIds().isEmpty()) {
            all = repository.findAllBySocietyIdInAndDate(me.getSocietyIds(), target);
        } else {
            all = List.of();
        }
        return all.stream()
                .sorted(Comparator.comparing(Attendance::getMarkedAt).reversed())
                .map(AttendanceDto::from)
                .toList();
    }

    public List<AttendanceDto> history(Long vehicleId, LocalDate start, LocalDate end) {
        vehicleService.findAuthorized(vehicleId);
        if (start == null || end == null) {
            throw new BadRequestException("start and end dates are required");
        }
        return repository.findAllByVehicleIdAndDateBetween(vehicleId, start, end).stream()
                .sorted(Comparator.comparing(Attendance::getDate).reversed())
                .map(AttendanceDto::from)
                .toList();
    }

    public AttendanceDto get(Long id) {
        return AttendanceDto.from(findAuthorized(id));
    }

    @Transactional
    public AttendanceDto upsert(AttendanceRequest req) {
        Vehicle vehicle = vehicleService.findAuthorized(req.getVehicleId());
        Cleaner cleaner = cleanerService.findAuthorized(req.getCleanerId());

        if (req.getStatus() == AttendanceStatus.PRESENT && !StringUtils.hasText(req.getPhotoUrl())) {
            throw new BadRequestException("Photo proof is required when status is PRESENT");
        }

        Attendance existing = repository.findByVehicleIdAndDate(vehicle.getId(), req.getDate()).orElse(null);
        Instant now = Instant.now();

        Attendance a = existing != null ? existing : Attendance.builder()
                .company(vehicle.getCompany())
                .vehicle(vehicle)
                .society(vehicle.getSociety())
                .customer(vehicle.getCustomer())
                .markedAt(req.getMarkedAt() == null ? now : req.getMarkedAt())
                .notified(false)
                .build();

        // Replace old photo if a new one was provided
        if (existing != null && req.getPhotoUrl() != null
                && !req.getPhotoUrl().equals(existing.getPhotoUrl())
                && StringUtils.hasText(existing.getPhotoPath())) {
            storageService.delete(existing.getPhotoPath());
        }

        a.setCleaner(cleaner);
        a.setDate(req.getDate());
        a.setStatus(req.getStatus());
        a.setPhotoUrl(req.getPhotoUrl());
        a.setPhotoPath(req.getPhotoPath());
        a.setNote(req.getNote());
        a.setStartTime(req.getStartTime());
        a.setLocationLat(req.getLocationLat());
        a.setLocationLng(req.getLocationLng());
        a.setLocationAddress(req.getLocationAddress());
        a.setLocationAccuracy(req.getLocationAccuracy());
        if (req.getMarkedAt() != null) a.setMarkedAt(req.getMarkedAt());
        a.setSyncedAt(now);
        a.setSource(req.getSource() == null ? "online" : req.getSource());

        return AttendanceDto.from(repository.save(a));
    }

    @Transactional
    public void delete(Long id) {
        Attendance a = findAuthorized(id);
        if (StringUtils.hasText(a.getPhotoPath())) storageService.delete(a.getPhotoPath());
        repository.delete(a);
    }

    public Attendance findAuthorized(Long id) {
        Attendance a = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance", id.toString()));
        AuthPrincipal me = currentUser.get();
        // SUPER_ADMIN can access all
        if (me.isSuperAdmin()) {
            return a;
        }
        // COMPANY_ADMIN can access attendance of their company
        if (me.isCompanyAdmin() && me.getCompanyId() != null
                && a.getCompany() != null && me.getCompanyId().equals(a.getCompany().getId())) {
            return a;
        }
        // Others check societyIds
        if (me.canAccessSociety(a.getSociety().getId())) {
            return a;
        }
        throw new ResourceNotFoundException("Attendance", id.toString());
    }
}
