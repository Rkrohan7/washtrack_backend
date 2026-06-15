package com.washtrack.app.repository;

import com.washtrack.app.common.enums.ApprovalStatus;
import com.washtrack.app.model.SocietyRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SocietyRequestRepository extends JpaRepository<SocietyRequest, Long> {

    List<SocietyRequest> findAllByCompanyId(Long companyId);

    List<SocietyRequest> findAllByCompanyIdAndStatus(Long companyId, ApprovalStatus status);

    List<SocietyRequest> findAllByRequestedById(Long customerId);

    long countByCompanyIdAndStatus(Long companyId, ApprovalStatus status);
}
