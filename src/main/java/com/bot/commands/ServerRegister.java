package com.bot.commands;

import com.bot.dto.request.ServerCreateReqDto;
import com.bot.utils.Components;
import com.bot.entity.ServerEntity;
import com.bot.mapper.ServerMapper;
import com.bot.repository.ServerRepository;
import com.bot.utils.Validations;
import com.jagrosh.jdautilities.command.Command;
import com.jagrosh.jdautilities.command.CommandEvent;
import net.dv8tion.jda.api.EmbedBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ServerRegister extends Command {


    private final ServerRepository serverRepository;
    private final  ServerMapper serverMapper;

    @Autowired
    public ServerRegister(ServerRepository serverRepository, ServerMapper serverMapper) {
        this.name = "register";
        this.serverRepository = serverRepository;
        this.serverMapper = serverMapper;
    }

    @Override
    protected void execute(CommandEvent event) {

        try {
            Validations validations = new Validations(serverRepository);
            Components components = new Components();

            String guildid = event.getGuild().getId();
            String name = event.getGuild().getName();

            if(validations.isGuildDb(guildid)) {
                EmbedBuilder embed = components.notice("#FF0000", "Esse servidor já está registrado");
                event.reply(embed.build());
                return;
            }

            ServerEntity server = serverMapper.toEntity(new ServerCreateReqDto(guildid, name));
            serverRepository.save(server);

            EmbedBuilder embed = components.notice("#008000","Seu servidor " + name + " foi registrado com sucesso");
            event.reply(embed.build());
        } catch (Exception e) {
            System.out.println("Error in:");
            e.printStackTrace();
        }

    }
}
