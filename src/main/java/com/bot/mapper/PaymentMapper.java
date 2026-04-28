package com.bot.mapper;

import com.bot.dto.request.PaymentCreateReqDto;
import com.bot.entity.PaymentEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PaymentMapper {
    PaymentEntity toEntity(PaymentCreateReqDto paymentCreateReqDto);
}
