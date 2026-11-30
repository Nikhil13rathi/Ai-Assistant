package com.nikhil.enterpriseai.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class AuthorizationService {
    private final CurrentUser currentUser;
    public AuthorizationService(CurrentUser currentUser) { this.currentUser = currentUser; }

    public void requireAnyRole(String... roles) {
        if (currentUser.isDemoUser()) return; // Local-only learning mode. Secure profile requires JWT.
        for (String role : roles) if (currentUser.roles().contains(role)) return;
        throw new AccessDeniedException("You are not authorized to perform this operation.");
    }
}
