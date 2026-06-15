package com.washtrack.app.repository;

import com.washtrack.app.common.enums.Status;
import com.washtrack.app.model.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    Optional<Company> findByCode(String code);

    boolean existsByCode(String code);

    List<Company> findAllByStatus(Status status);

    List<Company> findAllByIdIn(List<Long> ids);

    @Query("SELECT c FROM Company c WHERE c.planEndDate < :date AND c.status = 'ACTIVE'")
    List<Company> findExpiredPlans(@Param("date") LocalDate date);

    long countByStatus(Status status);
}
