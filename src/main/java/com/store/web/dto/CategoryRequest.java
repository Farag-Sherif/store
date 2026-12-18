package com.store.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank(message = "category name is required")
        @Size(max = 60, message = "category name must be at most 60 characters")
        String name
) {
}
