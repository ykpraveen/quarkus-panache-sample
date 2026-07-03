package com.example.orders.api;

import io.quarkus.runtime.annotations.RegisterForReflection;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

@RegisterForReflection
public record CreateOrderRequest(@NotEmpty List<@Valid CreateOrderItemRequest> items) {
}
