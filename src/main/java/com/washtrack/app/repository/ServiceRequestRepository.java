package com.washtrack.app.repository;

import com.washtrack.app.common.enums.ApprovalStatus;
import com.washtrack.app.model.ServiceRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {

    List<ServiceRequest> findAllByCustomerId(Long customerId);

    List<ServiceRequest> findAllByCompanyId(Long companyId);

    List<ServiceRequest> findAllByCompanyIdAndStatus(Long companyId, ApprovalStatus status);

    List<ServiceRequest> findAllByAssignedCleanerId(Long cleanerId);

    List<ServiceRequest> findAllByVehicleId(Long vehicleId);

    long countByCompanyIdAndStatus(Long companyId, ApprovalStatus status);
}
