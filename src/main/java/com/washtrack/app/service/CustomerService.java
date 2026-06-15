package com.washtrack.app.service;
import com.washtrack.app.dto.*;
import com.washtrack.app.repository.*;

import com.washtrack.app.model.*;

import com.washtrack.app.common.exception.ResourceNotFoundException;
import com.washtrack.app.dto.CustomerDto;
import com.washtrack.app.dto.CustomerRequest;
import com.washtrack.app.security.AuthPrincipal;
import com.washtrack.app.security.CurrentUser;
import com.washtrack.app.model.Society;
import com.washtrack.app.service.SocietyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository repository;
    private final SocietyService societyService;
    private final CurrentUser currentUser;

    public List<CustomerDto> list(Long societyId) {
        AuthPrincipal me = currentUser.get();
        List<Customer> all;
        if (societyId != null) {
            societyService.findAuthorized(societyId);
            all = repository.findAllBySocietyId(societyId);
        } else if (me.isSuperAdmin()) {
            all = repository.findAll();
        } else if (me.getCompanyId() != null) {
            // COMPANY_ADMIN: return all customers of their company
            all = repository.findAllByCompanyId(me.getCompanyId());
        } else if (me.getSocietyIds() != null && !me.getSocietyIds().isEmpty()) {
            all = repository.findAllBySocietyIdIn(me.getSocietyIds());
        } else {
            all = List.of();
        }
        return all.stream()
                .sorted(Comparator.comparing(Customer::getName))
                .map(CustomerDto::from)
                .toList();
    }

    public CustomerDto get(Long id) {
        return CustomerDto.from(findAuthorized(id));
    }

    @Transactional
    public CustomerDto create(CustomerRequest req) {
        Society society = societyService.findAuthorized(req.getSocietyId());
        Customer c = Customer.builder()
                .company(society.getCompany())
                .name(req.getName())
                .phone(req.getPhone())
                .email(req.getEmail())
                .society(society)
                .building(req.getBuilding())
                .flatNo(req.getFlatNo())
                .status(req.getStatus())
                .photoUrl(req.getPhotoUrl())
                .vehicleCount(0)
                .build();
        return CustomerDto.from(repository.save(c));
    }

    @Transactional
    public CustomerDto update(Long id, CustomerRequest req) {
        Customer c = findAuthorized(id);
        Society society = societyService.findAuthorized(req.getSocietyId());
        c.setName(req.getName());
        c.setPhone(req.getPhone());
        c.setEmail(req.getEmail());
        c.setSociety(society);
        c.setBuilding(req.getBuilding());
        c.setFlatNo(req.getFlatNo());
        c.setStatus(req.getStatus());
        if (req.getPhotoUrl() != null) c.setPhotoUrl(req.getPhotoUrl());
        return CustomerDto.from(repository.save(c));
    }

    @Transactional
    public void delete(Long id) {
        Customer c = findAuthorized(id);
        repository.delete(c);
    }

    public Customer findAuthorized(Long id) {
        Customer c = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id.toString()));
        AuthPrincipal me = currentUser.get();
        // SUPER_ADMIN can access all
        if (me.isSuperAdmin()) {
            return c;
        }
        // COMPANY_ADMIN can access customers of their company
        if (me.isCompanyAdmin() && me.getCompanyId() != null
                && c.getCompany() != null && me.getCompanyId().equals(c.getCompany().getId())) {
            return c;
        }
        // Others check societyIds
        if (me.canAccessSociety(c.getSociety().getId())) {
            return c;
        }
        throw new ResourceNotFoundException("Customer", id.toString());
    }
}
