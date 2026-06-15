package com.washtrack.app.service;

import com.washtrack.app.common.enums.SubscriptionStatus;
import com.washtrack.app.common.exception.BadRequestException;
import com.washtrack.app.common.exception.ResourceNotFoundException;
import com.washtrack.app.dto.CustomerSubscriptionDto;
import com.washtrack.app.dto.SubscriptionRequest;
import com.washtrack.app.model.*;
import com.washtrack.app.repository.CustomerSubscriptionRepository;
import com.washtrack.app.repository.PlanPricingRepository;
import com.washtrack.app.security.AuthPrincipal;
import com.washtrack.app.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final CustomerSubscriptionRepository subscriptionRepository;
    private final PlanPricingRepository pricingRepository;
    private final CustomerService customerService;
    private final VehicleService vehicleService;
    private final PlanService planService;
    private final CurrentUser currentUser;

    public List<CustomerSubscriptionDto> list(Long customerId, Long vehicleId, Long companyId) {
        AuthPrincipal me = currentUser.get();
        List<CustomerSubscription> all;

        if (customerId != null) {
            customerService.findAuthorized(customerId);
            all = subscriptionRepository.findAllByCustomerId(customerId);
        } else if (vehicleId != null) {
            vehicleService.findAuthorized(vehicleId);
            all = subscriptionRepository.findAllByVehicleId(vehicleId);
        } else if (companyId != null) {
            all = subscriptionRepository.findAllByCompanyId(companyId);
        } else if (me.getCompanyId() != null) {
            all = subscriptionRepository.findAllByCompanyId(me.getCompanyId());
        } else {
            all = List.of();
        }
        return all.stream().map(CustomerSubscriptionDto::from).toList();
    }

    public CustomerSubscriptionDto get(Long id) {
        CustomerSubscription s = findAuthorized(id);
        return CustomerSubscriptionDto.from(s);
    }

    @Transactional
    public CustomerSubscriptionDto create(SubscriptionRequest req) {
        Customer customer = customerService.findAuthorized(req.getCustomerId());
        Vehicle vehicle = vehicleService.findAuthorized(req.getVehicleId());
        Plan plan = planService.findAuthorized(req.getPlanId());

        // Check if vehicle already has active subscription
        Optional<CustomerSubscription> existing = subscriptionRepository.findByVehicleIdAndStatus(
                req.getVehicleId(), SubscriptionStatus.ACTIVE);
        if (existing.isPresent()) {
            throw new BadRequestException("Vehicle already has an active subscription");
        }

        // Calculate price
        int price = plan.getBasePrice();
        if (vehicle.getVehicleType() != null) {
            Optional<PlanPricing> pricing = pricingRepository.findByPlanIdAndSocietyIdAndVehicleType(
                    plan.getId(), customer.getSociety().getId(), vehicle.getVehicleType());
            if (pricing.isPresent()) {
                price = pricing.get().getPrice();
            }
        }

        LocalDate endDate = req.getStartDate().plusDays(plan.getDurationDays());

        CustomerSubscription s = CustomerSubscription.builder()
                .customer(customer)
                .vehicle(vehicle)
                .plan(plan)
                .startDate(req.getStartDate())
                .endDate(endDate)
                .amount(price)
                .status(SubscriptionStatus.ACTIVE)
                .washesRemaining(plan.getWashDaysPerMonth())
                .washesUsed(0)
                .build();

        return CustomerSubscriptionDto.from(subscriptionRepository.save(s));
    }

    @Transactional
    public CustomerSubscriptionDto cancel(Long id) {
        CustomerSubscription s = findAuthorized(id);
        s.setStatus(SubscriptionStatus.CANCELLED);
        return CustomerSubscriptionDto.from(subscriptionRepository.save(s));
    }

    @Transactional
    public CustomerSubscriptionDto pause(Long id) {
        CustomerSubscription s = findAuthorized(id);
        if (s.getStatus() != SubscriptionStatus.ACTIVE) {
            throw new BadRequestException("Only active subscriptions can be paused");
        }
        s.setStatus(SubscriptionStatus.PAUSED);
        return CustomerSubscriptionDto.from(subscriptionRepository.save(s));
    }

    @Transactional
    public CustomerSubscriptionDto resume(Long id) {
        CustomerSubscription s = findAuthorized(id);
        if (s.getStatus() != SubscriptionStatus.PAUSED) {
            throw new BadRequestException("Only paused subscriptions can be resumed");
        }
        s.setStatus(SubscriptionStatus.ACTIVE);
        return CustomerSubscriptionDto.from(subscriptionRepository.save(s));
    }

    @Transactional
    public void decrementWashes(Long vehicleId) {
        Optional<CustomerSubscription> opt = subscriptionRepository.findByVehicleIdAndStatus(
                vehicleId, SubscriptionStatus.ACTIVE);
        if (opt.isPresent()) {
            CustomerSubscription s = opt.get();
            int remaining = s.getWashesRemaining() != null ? s.getWashesRemaining() : 0;
            int used = s.getWashesUsed() != null ? s.getWashesUsed() : 0;
            s.setWashesRemaining(Math.max(0, remaining - 1));
            s.setWashesUsed(used + 1);
            subscriptionRepository.save(s);
        }
    }

    public CustomerSubscription findAuthorized(Long id) {
        CustomerSubscription s = subscriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription", id.toString()));
        AuthPrincipal me = currentUser.get();
        if (!me.canAccessCompany(s.getCustomer().getCompany().getId())) {
            throw new ResourceNotFoundException("Subscription", id.toString());
        }
        return s;
    }
}
