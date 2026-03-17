package com.bot.mapper;

import com.bot.dto.request.SubscriptionCreateReqDto;
import com.bot.entity.SubscriptionEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SubscriptionMapper {
    SubscriptionEntity toEntity(SubscriptionCreateReqDto subscriptionCreateReqDto);
}
