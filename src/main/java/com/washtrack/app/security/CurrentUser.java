package com.washtrack.app.security;

import com.washtrack.app.model.*;
import com.washtrack.app.repository.*;
import com.washtrack.app.dto.*;

import com.washtrack.app.common.exception.UnauthorizedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUser {

    public AuthPrincipal get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AuthPrincipal principal)) {
            throw new UnauthorizedException("Not authenticated");
        }
        return principal;
    }

    public Long id() {
        return get().getUserId();
    }
}
