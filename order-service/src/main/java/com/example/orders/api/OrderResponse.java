package com.example.orders.api;

import com.example.orders.domain.OrderStatus;
import java.time.OffsetDateTime;
import java.util.List;

public record OrderResponse(
    Long id,
    String customerId,
    OrderStatus status,
    List<OrderItemResponse> items,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt
) {
}
