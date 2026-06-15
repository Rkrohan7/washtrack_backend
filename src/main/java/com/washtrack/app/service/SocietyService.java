package com.washtrack.app.service;
import com.washtrack.app.dto.*;
import com.washtrack.app.repository.*;

import com.washtrack.app.model.*;

import com.washtrack.app.common.enums.Status;
import com.washtrack.app.common.exception.ConflictException;
import com.washtrack.app.common.exception.ResourceNotFoundException;
import com.washtrack.app.security.AuthPrincipal;
import com.washtrack.app.security.CurrentUser;
import com.washtrack.app.dto.SocietyDto;
import com.washtrack.app.dto.SocietyRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SocietyService {

    private final SocietyRepository repository;
    private final CompanyRepository companyRepository;
    private final CurrentUser currentUser;

    public List<SocietyDto> list() {
        AuthPrincipal me = currentUser.get();
        List<Society> all;
        if (me.isSuperAdmin()) {
            all = repository.findAll();
        } else if (me.getCompanyId() != null) {
            // COMPANY_ADMIN: return all societies of their company
            all = repository.findAllByCompanyId(me.getCompanyId());
        } else if (me.getSocietyIds() != null && !me.getSocietyIds().isEmpty()) {
            all = repository.findAllByIdIn(me.getSocietyIds());
        } else {
            all = List.of();
        }
        return all.stream()
                .sorted(Comparator.comparing(Society::getName))
                .map(SocietyDto::from)
                .toList();
    }

    public SocietyDto get(Long id) {
        Society s = findAuthorized(id);
        return SocietyDto.from(s);
    }

    @Transactional
    public SocietyDto create(SocietyRequest req) {
        if (repository.existsByCode(req.getCode())) {
            throw new ConflictException("Society code already exists: " + req.getCode());
        }
        AuthPrincipal me = currentUser.get();
        Company company = companyRepository.findById(me.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company", me.getCompanyId().toString()));

        List<String> wingsList = parseWings(req.getWings());
        String wingsStr = String.join(",", wingsList);
        Society s = Society.builder()
                .company(company)
                .name(req.getName())
                .code(req.getCode())
                .city(req.getCity())
                .address(req.getAddress())
                .ratePerWash(req.getRatePerWash())
                .wingsCount(wingsList.size())
                .buildings(wingsStr)
                .wings(wingsStr)
                .status(req.getStatus() == null ? Status.ACTIVE : req.getStatus())
                .logoUrl(req.getLogoUrl())
                .totalCustomers(0)
                .totalVehicles(0)
                .build();
        return SocietyDto.from(repository.save(s));
    }

    @Transactional
    public SocietyDto update(Long id, SocietyRequest req) {
        Society s = findAuthorized(id);
        if (!s.getCode().equals(req.getCode()) && repository.existsByCode(req.getCode())) {
            throw new ConflictException("Society code already exists: " + req.getCode());
        }
        List<String> wingsList = parseWings(req.getWings());
        String wingsStr = String.join(",", wingsList);
        s.setName(req.getName());
        s.setCode(req.getCode());
        s.setCity(req.getCity());
        s.setAddress(req.getAddress());
        s.setRatePerWash(req.getRatePerWash());
        s.setWingsCount(wingsList.size());
        s.setBuildings(wingsStr);
        s.setWings(wingsStr);
        s.setStatus(req.getStatus());
        if (req.getLogoUrl() != null) s.setLogoUrl(req.getLogoUrl());
        return SocietyDto.from(repository.save(s));
    }

    @Transactional
    public void delete(Long id) {
        Society s = findAuthorized(id);
        repository.delete(s);
    }

    public Society findAuthorized(Long id) {
        Society s = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Society", id.toString()));
        AuthPrincipal me = currentUser.get();
        // SUPER_ADMIN can access all
        if (me.isSuperAdmin()) {
            return s;
        }
        // COMPANY_ADMIN can access societies of their company
        if (me.isCompanyAdmin() && me.getCompanyId() != null
                && s.getCompany() != null && me.getCompanyId().equals(s.getCompany().getId())) {
            return s;
        }
        // Others check societyIds
        if (me.canAccessSociety(id)) {
            return s;
        }
        throw new ResourceNotFoundException("Society", id.toString());
    }

    private String joinBuildings(List<String> buildings) {
        if (buildings == null || buildings.isEmpty()) return null;
        return String.join(",", buildings.stream().map(String::trim).filter(b -> !b.isBlank()).toList());
    }

    private List<String> parseWings(String wings) {
        if (wings == null || wings.isBlank()) return List.of();
        return java.util.Arrays.stream(wings.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .toList();
    }
}
