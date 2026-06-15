package com.washtrack.app.repository;

import com.washtrack.app.common.enums.AttendanceStatus;
import com.washtrack.app.model.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    Optional<Attendance> findByVehicleIdAndDate(Long vehicleId, LocalDate date);

    List<Attendance> findAllByDate(LocalDate date);

    List<Attendance> findAllBySocietyIdAndDate(Long societyId, LocalDate date);

    List<Attendance> findAllBySocietyIdInAndDate(List<Long> societyIds, LocalDate date);

    List<Attendance> findAllByVehicleIdAndDateBetween(Long vehicleId, LocalDate start, LocalDate end);

    List<Attendance> findAllByCustomerIdAndDateBetween(Long customerId, LocalDate start, LocalDate end);

    long countByVehicleIdAndStatusAndDateBetween(Long vehicleId, AttendanceStatus status,
                                                 LocalDate start, LocalDate end);

    long countByCleanerIdAndStatusAndDateBetween(Long cleanerId, AttendanceStatus status,
                                                 LocalDate start, LocalDate end);

    @Query("SELECT a.society.id AS societyId, a.status AS status, COUNT(a) AS cnt " +
            "FROM Attendance a WHERE a.date BETWEEN :start AND :end " +
            "AND (:societyIds IS NULL OR a.society.id IN :societyIds) " +
            "GROUP BY a.society.id, a.status")
    List<Object[]> aggregateBySocietyAndStatus(@Param("start") LocalDate start,
                                               @Param("end") LocalDate end,
                                               @Param("societyIds") List<Long> societyIds);

    // Company filtering
    List<Attendance> findAllByCompanyId(Long companyId);

    List<Attendance> findAllByCompanyIdAndDate(Long companyId, LocalDate date);

    List<Attendance> findAllByCompanyIdAndDateBetween(Long companyId, LocalDate start, LocalDate end);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.company.id = :companyId " +
            "AND a.status = :status AND a.date = :date")
    long countByCompanyIdAndStatusAndDate(@Param("companyId") Long companyId,
                                          @Param("status") AttendanceStatus status,
                                          @Param("date") LocalDate date);

    // Cleaner filtering
    List<Attendance> findAllByCleanerIdAndDate(Long cleanerId, LocalDate date);

    List<Attendance> findAllByCleanerIdAndDateBetween(Long cleanerId, LocalDate start, LocalDate end);
}
