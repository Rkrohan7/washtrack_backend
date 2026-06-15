package com.washtrack.app.repository;

import com.washtrack.app.common.enums.ImageType;
import com.washtrack.app.model.WashImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WashImageRepository extends JpaRepository<WashImage, Long> {

    List<WashImage> findAllByAttendanceId(Long attendanceId);

    List<WashImage> findAllByAttendanceIdAndImageType(Long attendanceId, ImageType imageType);

    void deleteAllByAttendanceId(Long attendanceId);
}
