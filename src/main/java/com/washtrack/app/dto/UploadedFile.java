package com.washtrack.app.dto;

import com.washtrack.app.model.*;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class UploadedFile {
    private String url;
    private String path;
}
