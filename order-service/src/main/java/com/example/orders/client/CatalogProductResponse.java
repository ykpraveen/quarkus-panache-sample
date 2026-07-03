package com.example.orders.client;

import io.quarkus.runtime.annotations.RegisterForReflection;
import java.math.BigDecimal;

@RegisterForReflection
public record CatalogProductResponse(
    Long id,
    String name,
    BigDecimal price
) {
}
