package com.washtrack.app.service;
import com.washtrack.app.dto.*;
import com.washtrack.app.repository.*;

import com.washtrack.app.model.*;

import com.washtrack.app.dto.AssignmentDto;
import com.washtrack.app.dto.AssignmentRequest;
import com.washtrack.app.model.Cleaner;
import com.washtrack.app.service.CleanerService;
import com.washtrack.app.common.exception.BadRequestException;
import com.washtrack.app.common.exception.ConflictException;
import com.washtrack.app.common.exception.ResourceNotFoundException;
import com.washtrack.app.security.AuthPrincipal;
import com.washtrack.app.security.CurrentUser;
import com.washtrack.app.model.Vehicle;
import com.washtrack.app.service.VehicleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AssignmentService {

    private final AssignmentRepository repository;
    private final CleanerService cleanerService;
    private final VehicleService vehicleService;
    private final CurrentUser currentUser;

    public List<AssignmentDto> list(Long societyId, Long cleanerId) {
        AuthPrincipal me = currentUser.get();
        List<Assignment> all;
        if (cleanerId != null) {
            cleanerService.findAuthorized(cleanerId);
            all = repository.findAllByCleanerIdAndActiveTrue(cleanerId);
        } else if (societyId != null) {
            all = repository.findAllBySocietyId(societyId);
        } else if (me.isSuperAdmin()) {
            all = repository.findAll();
        } else if (me.getCompanyId() != null) {
            // COMPANY_ADMIN: return all assignments for their company's societies
            all = repository.findAllBySocietyCompanyId(me.getCompanyId());
        } else if (me.getSocietyIds() != null && !me.getSocietyIds().isEmpty()) {
            all = repository.findAllBySocietyIdIn(me.getSocietyIds());
        } else {
            all = List.of();
        }
        return all.stream()
                .sorted(Comparator.comparing(Assignment::getCreatedAt).reversed())
                .map(AssignmentDto::from)
                .toList();
    }

    public AssignmentDto get(Long id) {
        return AssignmentDto.from(findAuthorized(id));
    }

    @Transactional
    public AssignmentDto create(AssignmentRequest req) {
        Cleaner cleaner = cleanerService.findAuthorized(req.getCleanerId());
        Vehicle vehicle = vehicleService.findAuthorized(req.getVehicleId());

        // Auto-add society to cleaner if admin is assigning
        Long societyId = vehicle.getSociety().getId();
        if (cleaner.getSocietyIds() == null || !cleaner.getSocietyIds().contains(societyId)) {
            if (cleaner.getSocietyIds() == null) {
                cleaner.setSocietyIds(new java.util.HashSet<>());
            }
            cleaner.getSocietyIds().add(societyId);
        }

        repository.findByCleanerIdAndVehicleId(cleaner.getId(), vehicle.getId())
                .ifPresent(a -> { throw new ConflictException("Assignment already exists for this cleaner+vehicle"); });

        Assignment a = Assignment.builder()
                .cleaner(cleaner)
                .vehicle(vehicle)
                .society(vehicle.getSociety())
                .building(req.getBuilding())
                .active(req.getActive() == null ? Boolean.TRUE : req.getActive())
                .createdBy(currentUser.id())
                .build();
        return AssignmentDto.from(repository.save(a));
    }

    @Transactional
    public AssignmentDto update(Long id, AssignmentRequest req) {
        Assignment a = findAuthorized(id);
        if (req.getBuilding() != null) a.setBuilding(req.getBuilding());
        if (req.getActive() != null) a.setActive(req.getActive());
        return AssignmentDto.from(repository.save(a));
    }

    @Transactional
    public void delete(Long id) {
        Assignment a = findAuthorized(id);
        repository.delete(a);
    }

    public Assignment findAuthorized(Long id) {
        Assignment a = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment", id.toString()));
        AuthPrincipal me = currentUser.get();
        // SUPER_ADMIN can access all
        if (me.isSuperAdmin()) {
            return a;
        }
        // COMPANY_ADMIN can access assignments in their company's societies
        if (me.isCompanyAdmin() && me.getCompanyId() != null
                && a.getSociety() != null && a.getSociety().getCompany() != null
                && me.getCompanyId().equals(a.getSociety().getCompany().getId())) {
            return a;
        }
        // Others check societyIds
        if (me.canAccessSociety(a.getSociety().getId())) {
            return a;
        }
        throw new ResourceNotFoundException("Assignment", id.toString());
    }
}
