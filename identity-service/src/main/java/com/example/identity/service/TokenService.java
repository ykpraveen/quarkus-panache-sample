package com.example.identity.service;

import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import java.time.Instant;
import java.time.Duration;
import java.util.Set;

@ApplicationScoped
public class TokenService {

    private static final long EXPIRATION_SECONDS = Duration.ofHours(1).toSeconds();

    @ConfigProperty(name = "security.jwt.issuer")
    String issuer;

    @ConfigProperty(name = "security.jwt.audience")
    String audience;

    public AuthToken issueToken(String userId, String email, String role) {
        long now = Instant.now().getEpochSecond();
        String token = Jwt.issuer(issuer)
                .subject(userId)
                .upn(email)
                .groups(Set.of(role))
                .audience(audience)
                .issuedAt(now)
                .expiresAt(now + EXPIRATION_SECONDS)
                .sign();
        return new AuthToken(token, EXPIRATION_SECONDS);
    }

    public record AuthToken(String token, long expiresIn) {
    }
}
