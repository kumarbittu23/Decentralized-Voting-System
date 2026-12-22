package com.voting.backend.auth;

import com.voting.backend.auth.dto.RegisterRequest;
import com.voting.backend.auth.dto.RegisterResponse;
import com.voting.backend.user.*;
import com.voting.backend.voter.*;

import jakarta.validation.Valid;
import java.util.Locale;
import java.nio.charset.StandardCharsets;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class AuthService {

    private final UserRepository userRepository;
    private final VoterProfileRepository voterRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            VoterProfileRepository voterRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.voterRepository = voterRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public RegisterResponse register(
            @Valid RegisterRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                "Password exceeds supported byte length"
            );
        }

        if (userRepository.existsByEmail(email)) {
            throw new org.springframework.dao.DataIntegrityViolationException(
                "Registration could not be completed"
            );
        }

        User user = new User();

        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(
            passwordEncoder.encode(request.password())
        );

        user.setRole(Role.VOTER);
        user.setStatus(UserStatus.PENDING);
        user.setEmailVerified(false);

        User savedUser = userRepository.saveAndFlush(user);

        VoterProfile profile = new VoterProfile();
        profile.setUser(savedUser);
        profile.setVerificationStatus(
            VerificationStatus.PENDING
        );

        voterRepository.save(profile);

        return new RegisterResponse(
            savedUser.getId(),
            savedUser.getStatus().name(),
            "Registration submitted for verification"
        );
    }
}

