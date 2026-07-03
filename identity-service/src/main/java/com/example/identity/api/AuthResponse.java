package com.example.identity.api;

import io.quarkus.runtime.annotations.RegisterForReflection;

@RegisterForReflection
public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {
}
