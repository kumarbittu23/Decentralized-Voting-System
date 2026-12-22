package com.voting.backend.security;

import com.voting.backend.config.PasswordConfig;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class PasswordSecurityTest {

    private final PasswordEncoder encoder =
        new PasswordConfig().passwordEncoder();

    @Test
    void passwordMustNotBeStoredAsPlainText() {
        String password = "TestPassword123!";
        String hash = encoder.encode(password);

        assertNotEquals(password, hash);
        assertTrue(encoder.matches(password, hash));
    }

    @Test
    void wrongPasswordMustBeRejected() {
        String hash = encoder.encode("TestPassword123!");

        assertFalse(encoder.matches("WrongPassword", hash));
    }

    @Test
    void samePasswordMustGenerateDifferentHashes() {
        String password = "TestPassword123!";

        assertNotEquals(
            encoder.encode(password),
            encoder.encode(password)
        );
    }
}
