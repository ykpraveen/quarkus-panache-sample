package com.example.catalog.api;

import io.quarkus.runtime.annotations.RegisterForReflection;
import java.time.OffsetDateTime;

@RegisterForReflection
public record CategoryResponse(
    Long id,
    String name,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt
) {
}
