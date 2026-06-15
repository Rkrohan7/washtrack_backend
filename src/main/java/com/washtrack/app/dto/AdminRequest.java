package com.washtrack.app.dto;

import com.washtrack.app.model.*;

import com.washtrack.app.common.enums.Status;
import com.washtrack.app.common.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class AdminRequest {

    @NotBlank
    private String name;

    @Email
    @NotBlank
    private String email;

    private String phone;

    @Size(min = 6, max = 100)
    private String password;

    @NotNull
    private UserRole role;

    @NotNull
    private Status status;

    private String photoUrl;

    private List<Long> societyIds;
}
