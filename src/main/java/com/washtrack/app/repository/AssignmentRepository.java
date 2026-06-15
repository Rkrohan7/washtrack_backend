package com.washtrack.app.repository;

import com.washtrack.app.model.*;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    Optional<Assignment> findByCleanerIdAndVehicleId(Long cleanerId, Long vehicleId);

    List<Assignment> findAllByCleanerIdAndActiveTrue(Long cleanerId);

    List<Assignment> findAllBySocietyId(Long societyId);

    List<Assignment> findAllBySocietyIdIn(List<Long> societyIds);

    List<Assignment> findAllByVehicleId(Long vehicleId);

    List<Assignment> findAllBySocietyCompanyId(Long companyId);
}
