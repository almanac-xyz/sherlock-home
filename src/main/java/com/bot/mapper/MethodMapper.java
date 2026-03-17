package com.bot.mapper;

import com.bot.dto.request.MethodCreateReqDto;
import com.bot.entity.MethodEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MethodMapper {
    MethodEntity toEntity(MethodCreateReqDto methodCreateReqDto);
}
