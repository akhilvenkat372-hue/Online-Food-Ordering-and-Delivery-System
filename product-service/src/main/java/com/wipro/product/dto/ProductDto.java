package com.wipro.product.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductDto(
        @NotBlank String name,
        String description,
        @NotNull @Positive BigDecimal price,
        String imageUrl,
        @Positive @Max(5.0) Double rating,
        @NotNull Long categoryId
) {
}
