package com.bot.mapper;

import com.bot.dto.request.ServerCreateReqDto;
import com.bot.entity.ServerEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ServerMapper {

    ServerEntity toEntity(ServerCreateReqDto serverCreateReqDto);

}
