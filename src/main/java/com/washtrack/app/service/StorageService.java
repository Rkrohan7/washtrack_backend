package com.washtrack.app.service;
import com.washtrack.app.dto.*;
import com.washtrack.app.repository.*;

import com.washtrack.app.model.*;

import org.springframework.web.multipart.MultipartFile;

public interface StorageService {

    UploadedFile upload(MultipartFile file, String folder, String fileNameWithoutExt);

    void delete(String path);
}
