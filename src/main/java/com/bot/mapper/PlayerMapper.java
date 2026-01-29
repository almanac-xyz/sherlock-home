package com.bot.mapper;

import com.bot.dto.request.PlayerCreateReqDto;
import com.bot.entity.PlayerEntity;
import com.bot.entity.ServerEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PlayerMapper {

    PlayerEntity toEntity(PlayerCreateReqDto playerCreateReqDto);

}
