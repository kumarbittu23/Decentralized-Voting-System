package com.voting.backend.auth.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(

    @NotBlank
    @Size(min = 2, max = 150)
    String fullName,

    @NotBlank
    @Email
    @Size(max = 254)
    String email,

    @NotBlank
    @Size(min = 12, max = 72)
    String password

) {}
