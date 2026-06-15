package com.washtrack.app.controller;

import com.washtrack.app.model.*;
import com.washtrack.app.service.*;
import com.washtrack.app.dto.*;

import com.washtrack.app.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;

@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
public class FileUploadController {

    private static final Set<String> ALLOWED_FOLDERS = Set.of(
            "vehicles", "cleaners", "cleaners/aadhar", "attendance", "payments", "avatars", "societies"
    );

    private final StorageService storageService;

    @PostMapping("/upload")
    public ApiResponse<UploadedFile> upload(@RequestParam("file") MultipartFile file,
                                            @RequestParam("folder") String folder,
                                            @RequestParam(value = "fileName", required = false) String fileName) {
        if (!ALLOWED_FOLDERS.contains(folder)) {
            return ApiResponse.fail("Invalid folder: " + folder);
        }
        return ApiResponse.ok(storageService.upload(file, folder, fileName), "File uploaded");
    }
}
