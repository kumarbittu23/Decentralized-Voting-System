package com.voting.backend.security;

import com.voting.backend.admin.service.AdminAuthorizationService;
import com.voting.backend.user.*;

import java.util.UUID;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminAuthorizationTest {

    private final UserRepository users =
        mock(UserRepository.class);

    private final AdminAuthorizationService service =
        new AdminAuthorizationService(users);

    private final UUID id = UUID.randomUUID();

    private Jwt token(String role) {
        return Jwt.withTokenValue("test-token")
            .header("alg", "HS512")
            .subject(id.toString())
            .claim("role", role)
            .build();
    }

    private User account(Role role, UserStatus status) {

        User user = new User();
        user.setId(id);
        user.setRole(role);
        user.setStatus(status);
        user.setEmailVerified(true);

        when(users.findById(id))
            .thenReturn(Optional.of(user));

        return user;
    }

    @Test
    void activeAdminMustBeAllowed() {
        User admin = account(Role.ADMIN, UserStatus.ACTIVE);
        assertSame(admin, service.requireActiveAdmin(token("ADMIN")));
    }

    @Test
    void voterMustBeDenied() {
        assertThrows(AccessDeniedException.class,
            () -> service.requireActiveAdmin(token("VOTER")));
    }

    @Test
    void suspendedAdminMustBeDenied() {
        account(Role.ADMIN, UserStatus.SUSPENDED);
        assertThrows(AccessDeniedException.class,
            () -> service.requireActiveAdmin(token("ADMIN")));
    }

    @Test
    void staleAdminRoleMustBeDenied() {
        account(Role.VOTER, UserStatus.ACTIVE);
        assertThrows(AccessDeniedException.class,
            () -> service.requireActiveAdmin(token("ADMIN")));
    }

    @Test
    void unverifiedAdminMustBeDenied() {
        User admin = account(Role.ADMIN, UserStatus.ACTIVE);
        admin.setEmailVerified(false);
        assertThrows(AccessDeniedException.class,
            () -> service.requireActiveAdmin(token("ADMIN")));
    }

    @Test
    void missingAccountMustBeDenied() {
        when(users.findById(id)).thenReturn(Optional.empty());
        assertThrows(AccessDeniedException.class,
            () -> service.requireActiveAdmin(token("ADMIN")));
    }
}
