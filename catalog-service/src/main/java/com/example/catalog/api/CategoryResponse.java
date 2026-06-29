package com.example.catalog.api;

import java.time.OffsetDateTime;

public record CategoryResponse(
    Long id,
    String name,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt
) {
}
