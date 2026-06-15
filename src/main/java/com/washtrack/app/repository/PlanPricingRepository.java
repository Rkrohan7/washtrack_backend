package com.washtrack.app.repository;

import com.washtrack.app.common.enums.VehicleType;
import com.washtrack.app.model.PlanPricing;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlanPricingRepository extends JpaRepository<PlanPricing, Long> {

    List<PlanPricing> findAllByPlanId(Long planId);

    List<PlanPricing> findAllBySocietyId(Long societyId);

    Optional<PlanPricing> findByPlanIdAndSocietyIdAndVehicleType(Long planId, Long societyId, VehicleType vehicleType);

    void deleteAllByPlanId(Long planId);
}
