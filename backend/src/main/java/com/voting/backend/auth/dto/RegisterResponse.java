package com.voting.backend.auth.dto;

import java.util.UUID;

public record RegisterResponse(
    UUID userId,
    String status,
    String message
) {}
