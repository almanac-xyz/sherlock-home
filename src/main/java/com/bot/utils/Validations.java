package com.bot.utils;

import java.util.Optional;

import com.bot.entity.ServerEntity;
import com.bot.repository.ServerRepository;

public class Validations {

    private final ServerRepository serverRepository;

    public Validations(ServerRepository serverRepository) {
        this.serverRepository = serverRepository;
    }

    public boolean isGuildDb(String guildid) {

            Optional<ServerEntity> server = serverRepository.findServerEntityByGuildid(guildid);

            if(server.isPresent()) {
                return true;
            }
            return false;

        }

}
