package com.wipro.cart.dto;

import jakarta.validation.constraints.*;

public record AddToCartRequest(
        @NotNull Long productId,
        @NotNull @Positive Integer quantity,
        String productName,
        @Positive Double price,
        String imageUrl
) {
}
