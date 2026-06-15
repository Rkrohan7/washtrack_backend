package com.washtrack.app.repository;

import com.washtrack.app.common.enums.KycStatus;
import com.washtrack.app.common.enums.Status;
import com.washtrack.app.model.Cleaner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CleanerRepository extends JpaRepository<Cleaner, Long> {

    @Query("SELECT DISTINCT c FROM Cleaner c JOIN c.societyIds s WHERE s IN :societyIds")
    List<Cleaner> findAllBySocietyIdIn(@Param("societyIds") List<Long> societyIds);

    @Query("SELECT DISTINCT c FROM Cleaner c JOIN c.societyIds s WHERE s = :societyId")
    List<Cleaner> findAllBySocietyId(@Param("societyId") Long societyId);

    // Company filtering
    List<Cleaner> findAllByCompanyId(Long companyId);

    List<Cleaner> findAllByCompanyIdAndStatus(Long companyId, Status status);

    List<Cleaner> findAllByCompanyIdIn(List<Long> companyIds);

    long countByCompanyId(Long companyId);

    // KYC filtering
    List<Cleaner> findAllByKycStatus(KycStatus kycStatus);

    List<Cleaner> findAllByCompanyIdAndKycStatus(Long companyId, KycStatus kycStatus);

    // Phone lookup
    Optional<Cleaner> findByPhone(String phone);

    boolean existsByPhone(String phone);

    boolean existsByPhoneAndIdNot(String phone, Long id);
}
