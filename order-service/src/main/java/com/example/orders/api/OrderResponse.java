package com.example.orders.api;

import com.example.orders.domain.OrderStatus;
import io.quarkus.runtime.annotations.RegisterForReflection;
import java.time.OffsetDateTime;
import java.util.List;

@RegisterForReflection
public record OrderResponse(
    Long id,
    String customerId,
    OrderStatus status,
    List<OrderItemResponse> items,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt
) {
}
