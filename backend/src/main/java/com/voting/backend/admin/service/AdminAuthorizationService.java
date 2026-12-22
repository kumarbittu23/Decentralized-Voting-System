package com.voting.backend.admin.service;

import com.voting.backend.user.*;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;

@Service
public class AdminAuthorizationService {

    private final UserRepository users;

    public AdminAuthorizationService(UserRepository users) {
        this.users = users;
    }

    public User requireActiveAdmin(Jwt jwt) {

        if (jwt == null ||
                !"ADMIN".equals(jwt.getClaimAsString("role"))) {
            throw new AccessDeniedException("Access denied");
        }

        UUID id;

        try {
            id = UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException | NullPointerException ex) {
            throw new AccessDeniedException("Access denied");
        }

        User user = users.findById(id)
            .orElseThrow(() ->
                new AccessDeniedException("Access denied"));

        if (user.getRole() != Role.ADMIN ||
                user.getStatus() != UserStatus.ACTIVE ||
                !user.isEmailVerified()) {

            throw new AccessDeniedException("Access denied");
        }

        return user;
    }
}
