package com.example.orders.api;

import com.example.orders.domain.OrderStatus;
import io.quarkus.runtime.annotations.RegisterForReflection;
import jakarta.validation.constraints.NotNull;

@RegisterForReflection
public record UpdateOrderStatusRequest(@NotNull OrderStatus status) {
}
