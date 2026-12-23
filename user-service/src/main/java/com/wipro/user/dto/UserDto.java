package com.wipro.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserDto(
        @NotNull Long userId,
        @NotBlank String name,
        @NotBlank @Email String email,
        String phone,
        String address,
        String city,
        String country,
        String postalCode,
        String role
) {
}
