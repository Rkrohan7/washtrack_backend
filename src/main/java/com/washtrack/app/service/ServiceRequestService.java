package com.washtrack.app.service;

import com.washtrack.app.common.enums.ApprovalStatus;
import com.washtrack.app.common.exception.BadRequestException;
import com.washtrack.app.common.exception.ResourceNotFoundException;
import com.washtrack.app.dto.ServiceRequestApprovalRequest;
import com.washtrack.app.dto.ServiceRequestDto;
import com.washtrack.app.dto.ServiceRequestRequest;
import com.washtrack.app.model.*;
import com.washtrack.app.repository.ServiceRequestRepository;
import com.washtrack.app.security.AuthPrincipal;
import com.washtrack.app.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ServiceRequestService {

    private final ServiceRequestRepository repository;
    private final CustomerService customerService;
    private final VehicleService vehicleService;
    private final PlanService planService;
    private final CleanerService cleanerService;
    private final CurrentUser currentUser;

    public List<ServiceRequestDto> list(Long companyId, ApprovalStatus status) {
        AuthPrincipal me = currentUser.get();
        List<ServiceRequest> all;

        Long effectiveCompanyId = companyId != null ? companyId : me.getCompanyId();
        if (effectiveCompanyId != null) {
            if (status != null) {
                all = repository.findAllByCompanyIdAndStatus(effectiveCompanyId, status);
            } else {
                all = repository.findAllByCompanyId(effectiveCompanyId);
            }
        } else if (me.isSuperAdmin()) {
            all = repository.findAll();
        } else {
            all = List.of();
        }
        return all.stream().map(ServiceRequestDto::from).toList();
    }

    public ServiceRequestDto get(Long id) {
        ServiceRequest r = findAuthorized(id);
        return ServiceRequestDto.from(r);
    }

    @Transactional
    public ServiceRequestDto create(ServiceRequestRequest req, Long customerId) {
        Customer customer = customerService.findAuthorized(customerId);
        Vehicle vehicle = vehicleService.findAuthorized(req.getVehicleId());

        Plan plan = null;
        if (req.getPlanId() != null) {
            plan = planService.findAuthorized(req.getPlanId());
        }

        ServiceRequest r = ServiceRequest.builder()
                .customer(customer)
                .vehicle(vehicle)
                .company(customer.getCompany())
                .requestedPlan(plan)
                .requestType(req.getRequestType())
                .status(ApprovalStatus.PENDING)
                .note(req.getNote())
                .build();

        return ServiceRequestDto.from(repository.save(r));
    }

    @Transactional
    public ServiceRequestDto approve(Long id, ServiceRequestApprovalRequest req) {
        ServiceRequest r = findAuthorized(id);

        if (r.getStatus() != ApprovalStatus.PENDING) {
            throw new BadRequestException("Service request is not pending");
        }

        if (req.getStatus() == ApprovalStatus.APPROVED) {
            if (req.getAssignedCleanerId() == null) {
                throw new BadRequestException("Cleaner must be assigned when approving");
            }
            Cleaner cleaner = cleanerService.findAuthorized(req.getAssignedCleanerId());
            r.setAssignedCleaner(cleaner);
            r.setStatus(ApprovalStatus.APPROVED);
        } else if (req.getStatus() == ApprovalStatus.REJECTED) {
            r.setStatus(ApprovalStatus.REJECTED);
            r.setRejectionReason(req.getRejectionReason());
        }

        r.setReviewedBy(currentUser.id());
        r.setReviewedAt(Instant.now());

        return ServiceRequestDto.from(repository.save(r));
    }

    public ServiceRequest findAuthorized(Long id) {
        ServiceRequest r = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceRequest", id.toString()));
        AuthPrincipal me = currentUser.get();
        if (!me.canAccessCompany(r.getCompany().getId())) {
            throw new ResourceNotFoundException("ServiceRequest", id.toString());
        }
        return r;
    }
}
