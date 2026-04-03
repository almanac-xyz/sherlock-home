package com.bot.dto.request;

import com.bot.entity.ServerEntity;

import java.time.OffsetDateTime;
import java.util.Date;

public record TransactionQrCodePixCreateReqDto(
        String idtransaction,
        Integer amount,
        String status,
        Boolean devMode,
        String brCode,
        String brCodeBase64,
        Integer platformFee,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        OffsetDateTime expiresAt,
        ServerEntity server
) {
}
