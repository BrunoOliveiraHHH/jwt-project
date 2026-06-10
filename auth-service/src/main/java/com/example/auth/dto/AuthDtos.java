package com.example.auth.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public class AuthDtos {

    public record LoginRequest(
            @NotBlank String login,
            @NotBlank String senha
    ) {}

    public record RefreshRequest(
            @NotBlank String refreshToken
    ) {}

    public record TokenResponse(
            String accessToken,
            String refreshToken,
            String tokenType,
            long expiresIn,
            String login,
            List<String> roles
    ) {}
}
