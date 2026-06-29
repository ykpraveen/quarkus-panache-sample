package com.example.identity.service;

import com.example.identity.api.AuthResponse;
import com.example.identity.api.LoginRequest;
import com.example.identity.api.RegisterRequest;
import com.example.common.api.ApiException;
import com.example.identity.domain.UserEntity;
import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import org.eclipse.microprofile.faulttolerance.Bulkhead;
import io.smallrye.faulttolerance.api.RateLimit;

@ApplicationScoped
public class IdentityService {

    @Inject
    TokenService tokenService;

    @Bulkhead(5)
    @RateLimit(value = 5, window = 1, windowUnit = ChronoUnit.MINUTES)
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        if (UserEntity.findByEmail(normalizedEmail).isPresent()) {
            throw new ApiException(Response.Status.CONFLICT, "Email already registered");
        }

        UserEntity user = new UserEntity();
        user.setEmail(normalizedEmail);
        user.setPasswordHash(BcryptUtil.bcryptHash(request.password()));
        user.setRole(normalizeRole(request.role()));
        user.persistAndFlush();

        TokenService.AuthToken token = tokenService.issueToken(user.getId().toString(), user.getEmail(), user.getRole());
        return new AuthResponse(token.token(), "Bearer", token.expiresIn());
    }

    @Bulkhead(10)
    @RateLimit(value = 10, window = 1, windowUnit = ChronoUnit.SECONDS)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        UserEntity user = UserEntity.findByEmail(normalizedEmail)
                .filter(candidate -> BcryptUtil.matches(request.password(), candidate.getPasswordHash()))
                .orElseThrow(() -> new ApiException(Response.Status.UNAUTHORIZED, "Invalid credentials"));

        TokenService.AuthToken token = tokenService.issueToken(user.getId().toString(), user.getEmail(), user.getRole());
        return new AuthResponse(token.token(), "Bearer", token.expiresIn());
    }

    private String normalizeRole(String requestedRole) {
        if (requestedRole == null || requestedRole.isBlank()) {
            return "USER";
        }
        String role = requestedRole.trim().toUpperCase(Locale.ROOT);
        return "ADMIN".equals(role) ? "ADMIN" : "USER";
    }
}
