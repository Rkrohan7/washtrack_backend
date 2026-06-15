package com.washtrack.app.repository;

import com.washtrack.app.model.*;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findAllByBillId(Long billId);
    List<Payment> findAllByCustomerId(Long customerId);
    List<Payment> findAllBySocietyId(Long societyId);
    List<Payment> findAllBySocietyIdIn(List<Long> societyIds);
    List<Payment> findAllBySocietyIdAndPaidAtBetween(Long societyId, Instant start, Instant end);
    List<Payment> findAllBySocietyIdInAndPaidAtBetween(List<Long> societyIds, Instant start, Instant end);
}
