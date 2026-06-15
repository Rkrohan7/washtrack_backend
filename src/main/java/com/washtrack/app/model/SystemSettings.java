package com.washtrack.app.model;

import com.washtrack.app.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "system_settings",
        uniqueConstraints = @UniqueConstraint(name = "uk_setting_key", columnNames = {"setting_key"}))
public class SystemSettings extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "setting_key", nullable = false, length = 100)
    private String settingKey;

    @Column(name = "setting_value", nullable = false, length = 2000)
    private String settingValue;

    @Column(length = 500)
    private String description;

    @Column(name = "data_type", length = 16)
    private String dataType;
}
