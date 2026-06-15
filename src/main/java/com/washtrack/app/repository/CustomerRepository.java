package com.washtrack.app.repository;

import com.washtrack.app.common.enums.KycStatus;
import com.washtrack.app.common.enums.Status;
import com.washtrack.app.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    List<Customer> findAllBySocietyIdIn(List<Long> societyIds);

    List<Customer> findAllBySocietyId(Long societyId);

    long countBySocietyId(Long societyId);

    // Company filtering
    List<Customer> findAllByCompanyId(Long companyId);

    List<Customer> findAllByCompanyIdAndStatus(Long companyId, Status status);

    List<Customer> findAllByCompanyIdIn(List<Long> companyIds);

    long countByCompanyId(Long companyId);

    // Wing filtering
    List<Customer> findAllByWingId(Long wingId);

    // KYC filtering
    List<Customer> findAllByKycStatus(KycStatus kycStatus);

    List<Customer> findAllByCompanyIdAndKycStatus(Long companyId, KycStatus kycStatus);

    // Phone lookup
    Optional<Customer> findByPhone(String phone);

    boolean existsByPhone(String phone);

    boolean existsByPhoneAndIdNot(String phone, Long id);
}
