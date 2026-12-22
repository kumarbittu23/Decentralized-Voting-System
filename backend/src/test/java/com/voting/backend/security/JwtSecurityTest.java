package com.voting.backend.security;

import com.voting.backend.config.JwtConfig;
import com.voting.backend.user.*;

import java.util.Base64;
import java.util.UUID;
import java.security.SecureRandom;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.*;

import static org.junit.jupiter.api.Assertions.*;

class JwtSecurityTest {

    private final JwtConfig config = new JwtConfig();

    private SecretKey createKey() {
        byte[] bytes = new byte[64];
        new SecureRandom().nextBytes(bytes);

        return config.jwtSecretKey(
            Base64.getEncoder().encodeToString(bytes)
        );
    }

    private User activeUser() {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setRole(Role.VOTER);
        user.setStatus(UserStatus.ACTIVE);
        user.setEmailVerified(true);
        return user;
    }

    @Test
    void validTokenMustBeDecoded() {
        SecretKey key = createKey();

        JwtService service =
            new JwtService(config.jwtEncoder(key));

        User user = activeUser();

        Jwt jwt = config.jwtDecoder(key)
            .decode(service.generateAccessToken(user));

        assertEquals(
            user.getId().toString(), jwt.getSubject()
        );

        assertEquals("VOTER", jwt.getClaimAsString("role"));
    }

    @Test
    void wrongSigningKeyMustBeRejected() {
        SecretKey key = createKey();

        JwtService service =
            new JwtService(config.jwtEncoder(key));

        String token =
            service.generateAccessToken(activeUser());

        assertThrows(JwtException.class, () ->
            config.jwtDecoder(createKey()).decode(token)
        );
    }

    @Test
    void pendingAccountMustNotReceiveToken() {
        JwtService service =
            new JwtService(config.jwtEncoder(createKey()));

        User user = activeUser();
        user.setStatus(UserStatus.PENDING);

        assertThrows(IllegalStateException.class, () ->
            service.generateAccessToken(user)
        );
    }

    @Test
    void unverifiedAccountMustNotReceiveToken() {
        JwtService service =
            new JwtService(config.jwtEncoder(createKey()));

        User user = activeUser();
        user.setEmailVerified(false);

        assertThrows(IllegalStateException.class, () ->
            service.generateAccessToken(user)
        );
    }
}
