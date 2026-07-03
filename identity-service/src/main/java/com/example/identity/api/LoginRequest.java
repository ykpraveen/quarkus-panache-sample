package com.example.identity.api;

import io.quarkus.runtime.annotations.RegisterForReflection;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@RegisterForReflection
public record LoginRequest(
        @Email @NotBlank String email,
        @NotBlank String password
) {
}
