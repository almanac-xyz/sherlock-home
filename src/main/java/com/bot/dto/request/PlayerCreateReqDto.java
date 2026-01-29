package com.bot.dto.request;

import com.bot.entity.PlayerEntity;
import com.bot.entity.ServerEntity;
import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.util.Date;

public record PlayerCreateReqDto (

        String memberid,

        String username,

        String guildname,

        PlayerEntity.Status status,

        Boolean isguildmembrer,

        ServerEntity server

) {
}
