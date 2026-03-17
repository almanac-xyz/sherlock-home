package com.bot.dto.request;

import com.bot.entity.MethodEntity;

public record MethodCreateReqDto(
        MethodEntity.Method description
) {
}
