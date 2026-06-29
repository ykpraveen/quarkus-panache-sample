package com.example.catalog.api;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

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
