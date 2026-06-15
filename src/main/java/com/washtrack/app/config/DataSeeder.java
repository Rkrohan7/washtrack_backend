package com.washtrack.app.config;

import com.washtrack.app.model.*;
import com.washtrack.app.repository.*;

import com.washtrack.app.model.Admin;
import com.washtrack.app.repository.AdminRepository;
import com.washtrack.app.common.enums.Status;
import com.washtrack.app.common.enums.UserRole;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.super-admin-email:admin@washtrack.com}")
    private String email;

    @Value("${app.seed.super-admin-password:admin@123}")
    private String password;

    @Override
    public void run(String... args) {
        if (adminRepository.count() > 0) return;

        Admin admin = Admin.builder()
                .name("Super Admin")
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .role(UserRole.SUPER_ADMIN)
                .status(Status.ACTIVE)
                .societyIds(new HashSet<>())
                .build();
        adminRepository.save(admin);
        log.info("Seeded initial super-admin: {} (please change the password)", email);
    }
}
