package com.voting.backend.security;

import com.voting.backend.user.User;
import com.voting.backend.user.UserStatus;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

@Service
public class JwtService {

    private final JwtEncoder encoder;

    public JwtService(JwtEncoder encoder) {
        this.encoder = encoder;
    }

    public String generateAccessToken(User user) {

        if (user.getStatus() != UserStatus.ACTIVE
                || !user.isEmailVerified()) {
            throw new IllegalStateException(
                "Account is not authorized"
            );
        }

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer("decentralized-voting")
            .subject(user.getId().toString())
            .issuedAt(now)
            .expiresAt(now.plusSeconds(900))
            .id(UUID.randomUUID().toString())
            .claim("role", user.getRole().name())
            .build();

        JwsHeader header = JwsHeader
            .with(MacAlgorithm.HS512)
            .build();

        return encoder.encode(
            JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }
}
