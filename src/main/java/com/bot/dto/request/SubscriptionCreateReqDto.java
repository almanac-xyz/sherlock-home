package com.bot.dto.request;

import java.time.LocalDateTime;

import com.bot.entity.PlanEntity;
import com.bot.entity.ServerEntity;
import com.bot.entity.SubscriptionEntity;

public record SubscriptionCreateReqDto(
        ServerEntity server,
        PlanEntity plan,
        SubscriptionEntity.Status status,
        LocalDateTime currentperiodstart,
        LocalDateTime currentperiodend
) {
}
