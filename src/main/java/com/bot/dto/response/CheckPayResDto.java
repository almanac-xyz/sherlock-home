package com.bot.dto.response;

public record CheckPayResDto(
        boolean success,
        CheckPayData data,
        String error
) {
}
