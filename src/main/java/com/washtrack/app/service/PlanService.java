package com.washtrack.app.service;

import com.washtrack.app.common.enums.Status;
import com.washtrack.app.common.exception.ResourceNotFoundException;
import com.washtrack.app.dto.PlanDto;
import com.washtrack.app.dto.PlanPricingDto;
import com.washtrack.app.dto.PlanPricingRequest;
import com.washtrack.app.dto.PlanRequest;
import com.washtrack.app.model.Company;
import com.washtrack.app.model.Plan;
import com.washtrack.app.model.PlanPricing;
import com.washtrack.app.model.Society;
import com.washtrack.app.repository.PlanPricingRepository;
import com.washtrack.app.repository.PlanRepository;
import com.washtrack.app.security.AuthPrincipal;
import com.washtrack.app.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PlanService {

    private final PlanRepository planRepository;
    private final PlanPricingRepository pricingRepository;
    private final CompanyService companyService;
    private final SocietyService societyService;
    private final CurrentUser currentUser;

    public List<PlanDto> list(Long companyId) {
        AuthPrincipal me = currentUser.get();
        List<Plan> all;
        if (companyId != null) {
            companyService.findAuthorized(companyId);
            all = planRepository.findAllByCompanyId(companyId);
        } else if (me.isSuperAdmin()) {
            all = planRepository.findAll();
        } else if (me.getCompanyId() != null) {
            all = planRepository.findAllByCompanyId(me.getCompanyId());
        } else {
            all = List.of();
        }
        return all.stream().map(PlanDto::from).toList();
    }

    public PlanDto get(Long id) {
        Plan p = findAuthorized(id);
        return PlanDto.from(p);
    }

    @Transactional
    public PlanDto create(PlanRequest req) {
        AuthPrincipal me = currentUser.get();
        Long companyId = me.getCompanyId();
        if (companyId == null) {
            throw new ResourceNotFoundException("Company", "null");
        }
        Company company = companyService.findAuthorized(companyId);

        Plan p = Plan.builder()
                .company(company)
                .name(req.getName())
                .type(req.getType())
                .description(req.getDescription())
                .washDaysPerMonth(req.getWashDaysPerMonth())
                .customDaysInterval(req.getCustomDaysInterval())
                .durationDays(req.getDurationDays())
                .washDays(req.getWashDays() != null ? new HashSet<>(req.getWashDays()) : new HashSet<>())
                .basePrice(req.getBasePrice())
                .status(req.getStatus() != null ? req.getStatus() : Status.ACTIVE)
                .build();
        return PlanDto.from(planRepository.save(p));
    }

    @Transactional
    public PlanDto update(Long id, PlanRequest req) {
        Plan p = findAuthorized(id);
        p.setName(req.getName());
        p.setType(req.getType());
        p.setDescription(req.getDescription());
        p.setWashDaysPerMonth(req.getWashDaysPerMonth());
        p.setCustomDaysInterval(req.getCustomDaysInterval());
        p.setDurationDays(req.getDurationDays());
        if (req.getWashDays() != null) {
            p.setWashDays(new HashSet<>(req.getWashDays()));
        }
        p.setBasePrice(req.getBasePrice());
        if (req.getStatus() != null) p.setStatus(req.getStatus());
        return PlanDto.from(planRepository.save(p));
    }

    @Transactional
    public void delete(Long id) {
        Plan p = findAuthorized(id);
        planRepository.delete(p);
    }

    @Transactional
    public PlanPricingDto setPricing(PlanPricingRequest req) {
        Plan plan = findAuthorized(req.getPlanId());
        Society society = societyService.findAuthorized(req.getSocietyId());

        PlanPricing pricing = pricingRepository
                .findByPlanIdAndSocietyIdAndVehicleType(req.getPlanId(), req.getSocietyId(), req.getVehicleType())
                .orElse(PlanPricing.builder()
                        .plan(plan)
                        .society(society)
                        .vehicleType(req.getVehicleType())
                        .build());

        pricing.setPrice(req.getPrice());
        return PlanPricingDto.from(pricingRepository.save(pricing));
    }

    public List<PlanPricingDto> getPricing(Long planId) {
        findAuthorized(planId);
        return pricingRepository.findAllByPlanId(planId).stream()
                .map(PlanPricingDto::from)
                .toList();
    }

    public List<PlanDto> getAvailablePlans(Long societyId) {
        Society society = societyService.findAuthorized(societyId);
        return planRepository.findAllByCompanyIdAndStatus(society.getCompany().getId(), Status.ACTIVE).stream()
                .map(PlanDto::from)
                .toList();
    }

    public Plan findAuthorized(Long id) {
        Plan p = planRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Plan", id.toString()));
        AuthPrincipal me = currentUser.get();
        if (!me.canAccessCompany(p.getCompany().getId())) {
            throw new ResourceNotFoundException("Plan", id.toString());
        }
        return p;
    }
}
