package com.washtrack.app.dto;

import com.washtrack.app.model.*;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.storage.gcs")
public class StorageProperties {
    private String bucket;
    private String projectId;
    private String credentialsPath;
    private String publicBaseUrl;
}
