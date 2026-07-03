package com.example.catalog.api;

import io.quarkus.runtime.annotations.RegisterForReflection;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@RegisterForReflection
public record CreateCategoryRequest(@NotBlank @Size(max = 120) String name) {
}
