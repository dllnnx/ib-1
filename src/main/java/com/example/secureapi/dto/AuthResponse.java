package com.example.secureapi.dto;

public record AuthResponse(
        String token,
        String tokenType,
        long expiresInSeconds) {
}
