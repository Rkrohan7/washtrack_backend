package com.washtrack.app.service;
import com.washtrack.app.dto.*;
import com.washtrack.app.repository.*;

import com.washtrack.app.model.*;

import com.washtrack.app.common.enums.Status;
import com.washtrack.app.common.exception.ResourceNotFoundException;
import com.washtrack.app.model.Customer;
import com.washtrack.app.service.CustomerService;
import com.washtrack.app.security.AuthPrincipal;
import com.washtrack.app.security.CurrentUser;
import com.washtrack.app.service.StorageService;
import com.washtrack.app.dto.VehicleDto;
import com.washtrack.app.dto.VehicleRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VehicleService {

    private final VehicleRepository repository;
    private final CustomerService customerService;
    private final CurrentUser currentUser;
    private final StorageService storageService;

    public List<VehicleDto> list(Long customerId, Long societyId) {
        AuthPrincipal me = currentUser.get();
        List<Vehicle> all;
        if (customerId != null) {
            customerService.findAuthorized(customerId);
            all = repository.findAllByCustomerId(customerId);
        } else if (societyId != null) {
            all = repository.findAllBySocietyId(societyId);
        } else if (me.isSuperAdmin()) {
            all = repository.findAll();
        } else if (me.getCompanyId() != null) {
            // COMPANY_ADMIN: return all vehicles of their company
            all = repository.findAllByCompanyId(me.getCompanyId());
        } else if (me.getSocietyIds() != null && !me.getSocietyIds().isEmpty()) {
            all = repository.findAllBySocietyIdIn(me.getSocietyIds());
        } else {
            all = List.of();
        }
        return all.stream()
                .sorted(Comparator.comparing(Vehicle::getRegNumber))
                .map(VehicleDto::from)
                .toList();
    }

    public VehicleDto get(Long id) {
        return VehicleDto.from(findAuthorized(id));
    }

    @Transactional
    public VehicleDto create(VehicleRequest req) {
        Customer customer = customerService.findAuthorized(req.getCustomerId());
        Vehicle v = Vehicle.builder()
                .company(customer.getCompany())
                .customer(customer)
                .society(customer.getSociety())
                .type(req.getType())
                .make(req.getMake())
                .model(req.getModel())
                .regNumber(req.getRegNumber())
                .color(req.getColor())
                .imageUrl(req.getImageUrl())
                .imagePath(req.getImagePath())
                .status(req.getStatus() == null ? Status.ACTIVE : req.getStatus())
                .build();
        return VehicleDto.from(repository.save(v));
    }

    @Transactional
    public VehicleDto update(Long id, VehicleRequest req) {
        Vehicle v = findAuthorized(id);
        Customer customer = customerService.findAuthorized(req.getCustomerId());
        v.setCustomer(customer);
        v.setSociety(customer.getSociety());
        v.setType(req.getType());
        v.setMake(req.getMake());
        v.setModel(req.getModel());
        v.setRegNumber(req.getRegNumber());
        v.setColor(req.getColor());
        if (req.getStatus() != null) v.setStatus(req.getStatus());
        // Replace image: delete old file in storage if path changed
        if (req.getImageUrl() != null && !req.getImageUrl().equals(v.getImageUrl())) {
            if (StringUtils.hasText(v.getImagePath())) {
                storageService.delete(v.getImagePath());
            }
            v.setImageUrl(req.getImageUrl());
            v.setImagePath(req.getImagePath());
        }
        return VehicleDto.from(repository.save(v));
    }

    @Transactional
    public void delete(Long id) {
        Vehicle v = findAuthorized(id);
        if (StringUtils.hasText(v.getImagePath())) {
            storageService.delete(v.getImagePath());
        }
        repository.delete(v);
    }

    public Vehicle findAuthorized(Long id) {
        Vehicle v = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", id.toString()));
        AuthPrincipal me = currentUser.get();
        // SUPER_ADMIN can access all
        if (me.isSuperAdmin()) {
            return v;
        }
        // COMPANY_ADMIN can access vehicles of their company
        if (me.isCompanyAdmin() && me.getCompanyId() != null
                && v.getCompany() != null && me.getCompanyId().equals(v.getCompany().getId())) {
            return v;
        }
        // Others check societyIds
        if (me.canAccessSociety(v.getSociety().getId())) {
            return v;
        }
        throw new ResourceNotFoundException("Vehicle", id.toString());
    }
}
