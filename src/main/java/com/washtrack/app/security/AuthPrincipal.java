package com.washtrack.app.security;

import com.washtrack.app.common.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class AuthPrincipal {
    private Long userId;
    private String email;
    private UserRole role;
    private Long companyId;
    private List<Long> societyIds;

    public boolean isSuperAdmin() {
        return role == UserRole.SUPER_ADMIN;
    }

    public boolean isCompanyAdmin() {
        return role == UserRole.COMPANY_ADMIN;
    }

    public boolean isCustomer() {
        return role == UserRole.CUSTOMER;
    }

    public boolean isCleaner() {
        return role == UserRole.CLEANER;
    }

    public boolean canAccessCompany(Long targetCompanyId) {
        if (isSuperAdmin()) return true;
        return companyId != null && companyId.equals(targetCompanyId);
    }

    public boolean canAccessSociety(Long societyId) {
        if (isSuperAdmin()) return true;
        return societyIds != null && societyIds.contains(societyId);
    }
}
