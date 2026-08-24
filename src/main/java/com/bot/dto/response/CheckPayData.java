package com.bot.dto.response;

public record CheckPayData(
        String id,
        String status,
        String expiresAt
) {
}
