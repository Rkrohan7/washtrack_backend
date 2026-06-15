package com.washtrack.app.repository;

import com.washtrack.app.model.SystemSettings;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SystemSettingsRepository extends JpaRepository<SystemSettings, Long> {

    Optional<SystemSettings> findBySettingKey(String settingKey);

    boolean existsBySettingKey(String settingKey);
}
