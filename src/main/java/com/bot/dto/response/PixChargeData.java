package com.bot.dto.response;

import java.time.OffsetDateTime;
import java.util.Map;

public record PixChargeData(
        String id,
        int amount,
        String status,
        boolean devMode,
        String brCode,
        String brCodeBase64,
        int platformFee,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        OffsetDateTime expiresAt,
        Map<String, Object> metadata
) {
}
