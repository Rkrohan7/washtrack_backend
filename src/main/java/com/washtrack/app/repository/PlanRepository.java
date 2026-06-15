package com.washtrack.app.repository;

import com.washtrack.app.common.enums.PlanType;
import com.washtrack.app.common.enums.Status;
import com.washtrack.app.model.Plan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlanRepository extends JpaRepository<Plan, Long> {

    List<Plan> findAllByCompanyId(Long companyId);

    List<Plan> findAllByCompanyIdAndStatus(Long companyId, Status status);

    List<Plan> findAllByCompanyIdAndType(Long companyId, PlanType type);

    List<Plan> findAllByCompanyIdIn(List<Long> companyIds);

    long countByCompanyId(Long companyId);
}
