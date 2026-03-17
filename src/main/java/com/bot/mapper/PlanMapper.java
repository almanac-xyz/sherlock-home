package com.bot.mapper;

import com.bot.dto.request.PlanCreateReqDto;
import com.bot.entity.PlanEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PlanMapper {
    PlanEntity toEntity(PlanCreateReqDto planCreateReqDto);
}
