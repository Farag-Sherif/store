package com.store.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductRequest(
        @NotBlank(message = "product name is required")
        @Size(max = 255, message = "product name must be at most 255 characters")
        String name,

        @NotNull(message = "price is required")
        @Min(value = 1, message = "price must be greater than 0")
        Integer price,

        @NotNull(message = "stock is required")
        @Min(value = 0, message = "stock must be 0 or greater")
        Integer stock,

        @NotNull(message = "categoryId is required")
        Long categoryId,

        @NotNull(message = "supplierId is required")
        Long supplierId
) {
}
