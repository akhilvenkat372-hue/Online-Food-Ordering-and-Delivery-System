package com.wipro.order.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record OrderRequest(
        @NotNull Long userId,
        @NotBlank String address,
        @NotBlank String city,
        @NotNull List<OrderItemRequest> items
) {
    public record OrderItemRequest(
            @NotNull Long productId,
            @NotBlank String productName,
            @NotNull @Positive Double unitPrice,
            @NotNull @Positive Integer quantity
    ) {
    }
}
