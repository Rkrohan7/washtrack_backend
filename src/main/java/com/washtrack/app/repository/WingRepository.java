package com.washtrack.app.repository;

import com.washtrack.app.common.enums.Status;
import com.washtrack.app.model.Wing;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WingRepository extends JpaRepository<Wing, Long> {

    List<Wing> findAllBySocietyId(Long societyId);

    List<Wing> findAllBySocietyIdAndStatus(Long societyId, Status status);

    boolean existsBySocietyIdAndName(Long societyId, String name);

    long countBySocietyId(Long societyId);
}
