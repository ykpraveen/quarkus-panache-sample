package com.example.catalog.api;

import io.quarkus.runtime.annotations.RegisterForReflection;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@RegisterForReflection
public record ProductResponse(
    Long id,
    String name,
    String description,
    BigDecimal price,
    CategoryResponse category,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt
) {
}
