package com.voting.backend.auth.dto;

public record LoginResponse(
    String accessToken,
    String tokenType,
    long expiresIn,
    String role
) {}
