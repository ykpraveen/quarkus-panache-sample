package com.example.identity.api;

import io.quarkus.runtime.annotations.RegisterForReflection;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@RegisterForReflection
public record RegisterRequest(
        @Email @NotBlank String email,
        @NotBlank @Size(min = 8) @Pattern(regexp = ".*\\d.*", message = "password must contain at least one number") String password,
        String role
) {
}
