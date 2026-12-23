package com.wipro.auth.dto;

public record AuthResponse(String token, String email, String name, String role, long userId) {
}
