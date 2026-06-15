package com.washtrack.app.repository;

import com.washtrack.app.common.enums.Status;
import com.washtrack.app.model.Society;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SocietyRepository extends JpaRepository<Society, Long> {

    Optional<Society> findByCode(String code);

    boolean existsByCode(String code);

    List<Society> findAllByIdIn(List<Long> ids);

    // Company filtering
    List<Society> findAllByCompanyId(Long companyId);

    List<Society> findAllByCompanyIdAndStatus(Long companyId, Status status);

    List<Society> findAllByCompanyIdIn(List<Long> companyIds);

    long countByCompanyId(Long companyId);
}
