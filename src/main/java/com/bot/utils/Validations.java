package com.bot.utils;

import com.bot.entity.ServerEntity;
import com.bot.repository.ServerRepository;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.Optional;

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
