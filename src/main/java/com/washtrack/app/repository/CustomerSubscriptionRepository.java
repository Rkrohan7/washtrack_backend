package com.washtrack.app.repository;

import com.washtrack.app.common.enums.SubscriptionStatus;
import com.washtrack.app.model.CustomerSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CustomerSubscriptionRepository extends JpaRepository<CustomerSubscription, Long> {

    List<CustomerSubscription> findAllByCustomerId(Long customerId);

    List<CustomerSubscription> findAllByVehicleId(Long vehicleId);

    Optional<CustomerSubscription> findByVehicleIdAndStatus(Long vehicleId, SubscriptionStatus status);

    List<CustomerSubscription> findAllByStatusAndEndDateBefore(SubscriptionStatus status, LocalDate date);

    List<CustomerSubscription> findAllByStatus(SubscriptionStatus status);

    @Query("SELECT s FROM CustomerSubscription s WHERE s.customer.company.id = :companyId")
    List<CustomerSubscription> findAllByCompanyId(@Param("companyId") Long companyId);

    @Query("SELECT s FROM CustomerSubscription s WHERE s.customer.company.id = :companyId AND s.status = :status")
    List<CustomerSubscription> findAllByCompanyIdAndStatus(@Param("companyId") Long companyId, @Param("status") SubscriptionStatus status);

    @Query("SELECT s FROM CustomerSubscription s WHERE s.customer.society.id = :societyId")
    List<CustomerSubscription> findAllBySocietyId(@Param("societyId") Long societyId);

    @Query("SELECT COUNT(s) FROM CustomerSubscription s WHERE s.customer.company.id = :companyId AND s.status = :status")
    long countByCompanyIdAndStatus(@Param("companyId") Long companyId, @Param("status") SubscriptionStatus status);
}
