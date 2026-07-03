package com.example.orders.api;

import io.quarkus.runtime.annotations.RegisterForReflection;
import java.math.BigDecimal;

@RegisterForReflection
public record OrderItemResponse(
    Long productId,
    int quantity,
    BigDecimal unitPrice
) {
}
