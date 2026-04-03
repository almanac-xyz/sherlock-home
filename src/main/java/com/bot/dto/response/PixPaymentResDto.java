package com.bot.dto.response;

public record PixPaymentResDto(
        Boolean success,
        PixChargeData data,
        String error
) {
}
