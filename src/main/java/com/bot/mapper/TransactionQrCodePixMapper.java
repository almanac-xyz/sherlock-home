package com.bot.mapper;

import com.bot.dto.request.TransactionQrCodePixCreateReqDto;
import com.bot.entity.TransactionQrCodePixEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TransactionQrCodePixMapper {

    TransactionQrCodePixEntity toEntity(TransactionQrCodePixCreateReqDto transactionQrCodePixCreateReqDto);

}
