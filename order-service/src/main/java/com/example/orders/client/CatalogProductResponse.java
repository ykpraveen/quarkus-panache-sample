package com.example.orders.client;

import java.math.BigDecimal;

public record CatalogProductResponse(
    Long id,
    String name,
    BigDecimal price
) {
}
