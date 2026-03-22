package com.example.supportticketapi.dto.response;

public record AuthResponse(
        String token,
        String tokenType,
        UserSummaryResponse user
) {
}
