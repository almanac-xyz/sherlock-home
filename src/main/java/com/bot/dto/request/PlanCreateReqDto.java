package com.bot.dto.request;

import com.bot.entity.PlanEntity;

public record PlanCreateReqDto(
        String name,

        Integer price,

        PlanEntity.BillingCycle billingcycle
) {
}
