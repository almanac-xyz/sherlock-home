package com.bot.dto.request;

import com.bot.entity.PlayerEntity;
import com.bot.entity.ServerEntity;

public record PlayerCreateReqDto (

        String memberid,

        String username,

        String guildname,

        PlayerEntity.Status status,

        Boolean isguildmembrer,

        ServerEntity server

) {
}
