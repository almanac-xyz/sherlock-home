package com.bot.dto.request;

import com.bot.entity.MethodEntity;
import com.bot.entity.PlanEntity;
import com.bot.entity.ServerEntity;
import com.bot.entity.SubscriptionEntity;

import java.time.LocalDateTime;

public record SubscriptionCreateReqDto(
        ServerEntity server,
        MethodEntity method,
        PlanEntity plan,
        SubscriptionEntity.Status status,
        LocalDateTime currentperiodstart,
        LocalDateTime currentperiodend
) {
}
