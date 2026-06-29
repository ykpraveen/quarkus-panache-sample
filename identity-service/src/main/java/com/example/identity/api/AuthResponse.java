package com.example.identity.api;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {
}
