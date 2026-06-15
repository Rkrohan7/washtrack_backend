package com.washtrack.app.dto;

import com.washtrack.app.model.*;

import com.washtrack.app.dto.AdminDto;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponse {
    private String token;
    private String tokenType;
    private long expiresInMs;
    private AdminDto user;
}
