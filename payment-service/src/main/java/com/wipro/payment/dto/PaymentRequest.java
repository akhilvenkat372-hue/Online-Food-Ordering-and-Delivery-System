package com.wipro.payment.dto;

import jakarta.validation.constraints.*;

public record PaymentRequest(
        @NotNull Long orderId,
        @NotNull Long userId,
        @NotNull @Positive Double amount,
        @NotBlank String method,
        String cardNumber,
        String expiry,
        String cvv,
        String upiId
) {
}
