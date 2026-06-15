package com.washtrack.app.service;
import com.washtrack.app.dto.*;
import com.washtrack.app.repository.*;

import com.washtrack.app.model.*;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import com.washtrack.app.common.exception.BadRequestException;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileInputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class GcsStorageService implements StorageService {

    private final StorageProperties props;
    private Storage storage;

    @PostConstruct
    public void init() {
        try {
            StorageOptions.Builder builder = StorageOptions.newBuilder();
            if (StringUtils.hasText(props.getProjectId())) {
                builder.setProjectId(props.getProjectId());
            }
            if (StringUtils.hasText(props.getCredentialsPath())) {
                try (FileInputStream in = new FileInputStream(props.getCredentialsPath())) {
                    builder.setCredentials(GoogleCredentials.fromStream(in));
                }
            }
            this.storage = builder.build().getService();
            log.info("GCS storage initialized for bucket: {}", props.getBucket());
        } catch (Exception e) {
            log.warn("GCS init failed (uploads will not work until configured): {}", e.getMessage());
        }
    }

    @Override
    public UploadedFile upload(MultipartFile file, String folder, String fileNameWithoutExt) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }
        if (storage == null) {
            throw new BadRequestException("Storage is not configured");
        }

        String ext = extractExtension(file.getOriginalFilename());
        String base = StringUtils.hasText(fileNameWithoutExt) ? fileNameWithoutExt : UUID.randomUUID().toString();
        String path = folder + "/" + base + (ext.isEmpty() ? "" : "." + ext);

        BlobId blobId = BlobId.of(props.getBucket(), path);
        BlobInfo blobInfo = BlobInfo.newBuilder(blobId)
                .setContentType(file.getContentType())
                .build();

        try {
            storage.create(blobInfo, file.getBytes());
        } catch (IOException e) {
            throw new BadRequestException("File upload failed: " + e.getMessage());
        }

        String url = buildPublicUrl(path);
        return UploadedFile.builder().url(url).path(path).build();
    }

    @Override
    public void delete(String path) {
        if (storage == null || !StringUtils.hasText(path)) return;
        try {
            storage.delete(BlobId.of(props.getBucket(), path));
        } catch (Exception e) {
            log.warn("Failed to delete file {}: {}", path, e.getMessage());
        }
    }

    private String extractExtension(String filename) {
        if (filename == null) return "";
        int idx = filename.lastIndexOf('.');
        return (idx >= 0 && idx < filename.length() - 1) ? filename.substring(idx + 1) : "";
    }

    private String buildPublicUrl(String path) {
        String base = StringUtils.hasText(props.getPublicBaseUrl())
                ? props.getPublicBaseUrl().replaceAll("/$", "")
                : "https://storage.googleapis.com";
        return base + "/" + props.getBucket() + "/" + URLEncoder.encode(path, StandardCharsets.UTF_8)
                .replace("%2F", "/");
    }
}
