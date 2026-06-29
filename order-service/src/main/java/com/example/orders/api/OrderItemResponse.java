package com.example.orders.api;

import java.math.BigDecimal;

public record OrderItemResponse(
    Long productId,
    int quantity,
    BigDecimal unitPrice
) {
}
