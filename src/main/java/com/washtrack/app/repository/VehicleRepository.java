package com.washtrack.app.repository;

import com.washtrack.app.common.enums.Status;
import com.washtrack.app.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    List<Vehicle> findAllByCustomerId(Long customerId);

    List<Vehicle> findAllBySocietyId(Long societyId);

    List<Vehicle> findAllBySocietyIdIn(List<Long> societyIds);

    long countByCustomerId(Long customerId);

    long countBySocietyId(Long societyId);

    // Company filtering
    List<Vehicle> findAllByCompanyId(Long companyId);

    List<Vehicle> findAllByCompanyIdAndStatus(Long companyId, Status status);

    List<Vehicle> findAllByCompanyIdIn(List<Long> companyIds);

    long countByCompanyId(Long companyId);

    // Registration number lookup
    Optional<Vehicle> findByRegNumber(String regNumber);

    boolean existsByRegNumber(String regNumber);

    boolean existsByRegNumberAndIdNot(String regNumber, Long id);
}
