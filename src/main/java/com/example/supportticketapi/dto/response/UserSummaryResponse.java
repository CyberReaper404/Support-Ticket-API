package com.example.supportticketapi.dto.response;

import com.example.supportticketapi.enums.UserRole;

public record UserSummaryResponse(
        Long id,
        String fullName,
        String email,
        UserRole role
) {
}
