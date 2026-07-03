package com.example.catalog.api;

import io.quarkus.runtime.annotations.RegisterForReflection;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

@RegisterForReflection
public record CreateProductRequest(
        @NotBlank @Size(max = 160) String name,
        @Size(max = 512) String description,
        @NotNull @DecimalMin("0.01") BigDecimal price,
        @NotNull Long categoryId
) {
}
