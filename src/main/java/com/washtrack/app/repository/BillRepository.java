package com.washtrack.app.repository;

import com.washtrack.app.common.enums.BillStatus;
import com.washtrack.app.model.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface BillRepository extends JpaRepository<Bill, Long> {

    Optional<Bill> findByCustomerIdAndMonth(Long customerId, String month);

    List<Bill> findAllBySocietyId(Long societyId);

    List<Bill> findAllBySocietyIdIn(List<Long> societyIds);

    List<Bill> findAllByCustomerId(Long customerId);

    List<Bill> findAllBySocietyIdAndMonth(Long societyId, String month);

    long countBySocietyIdAndStatus(Long societyId, BillStatus status);

    // Company filtering
    List<Bill> findAllByCompanyId(Long companyId);

    List<Bill> findAllByCompanyIdAndMonth(Long companyId, String month);

    List<Bill> findAllByCompanyIdAndStatus(Long companyId, BillStatus status);

    long countByCompanyIdAndStatus(Long companyId, BillStatus status);

    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Bill b WHERE b.company.id = :companyId AND b.month = :month")
    BigDecimal sumTotalAmountByCompanyIdAndMonth(@Param("companyId") Long companyId, @Param("month") String month);

    @Query("SELECT COALESCE(SUM(b.amountPaid), 0) FROM Bill b WHERE b.company.id = :companyId AND b.month = :month")
    BigDecimal sumAmountPaidByCompanyIdAndMonth(@Param("companyId") Long companyId, @Param("month") String month);

    @Query("SELECT COALESCE(SUM(b.totalAmount - b.amountPaid), 0) FROM Bill b WHERE b.company.id = :companyId AND b.status != 'PAID'")
    BigDecimal sumOutstandingByCompanyId(@Param("companyId") Long companyId);
}
