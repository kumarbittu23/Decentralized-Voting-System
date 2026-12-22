package com.voting.backend.auth;

import com.voting.backend.auth.dto.*;
import com.voting.backend.security.JwtService;
import com.voting.backend.user.*;

import java.util.Locale;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.BadCredentialsException;

@Service
public class LoginService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final String dummyHash;

    public LoginService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.dummyHash = passwordEncoder.encode(
            UUID.randomUUID().toString()
        );
    }

    public LoginResponse login(LoginRequest request) {

        String email = request.email()
            .trim()
            .toLowerCase(Locale.ROOT);

        if (request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BadCredentialsException(
                "Invalid credentials"
            );
        }

        User user = userRepository.findByEmail(email)
            .orElse(null);

        String hash = user == null
            ? dummyHash
            : user.getPasswordHash();

        boolean valid = passwordEncoder.matches(
            request.password(), hash
        );

        if (!valid || user == null
                || user.getStatus() != UserStatus.ACTIVE
                || !user.isEmailVerified()) {

            throw new BadCredentialsException(
                "Invalid credentials"
            );
        }

        return new LoginResponse(
            jwtService.generateAccessToken(user),
            "Bearer",
            900,
            user.getRole().name()
        );
    }
}
