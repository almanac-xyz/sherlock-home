package com.bot.dto.response;

import java.time.OffsetDateTime;

public record CheckPayData(
        String id,
        String status,
        String expiresAt
) {
}
