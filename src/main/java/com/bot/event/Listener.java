package com.bot.event;

import com.bot.entity.PlayerEntity;
import com.bot.repository.PlayerRepository;
import com.bot.service.SchemaService;
import com.bot.tenant.TenantContext;
import net.dv8tion.jda.api.events.GenericEvent;
import net.dv8tion.jda.api.events.guild.GuildJoinEvent;
import net.dv8tion.jda.api.events.guild.member.GuildMemberRemoveEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.EventListener;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

public class Listener implements EventListener {

    private final PlayerRepository playerRepository;
    private final SchemaService schemaService;

    public Listener(PlayerRepository playerRepository, SchemaService schemaService) {
        this.playerRepository = playerRepository;
        this.schemaService = schemaService;
    }

    @Override
    public void onEvent(GenericEvent event) {
        System.out.println("Listening events");
        if(event instanceof MessageReceivedEvent) onMessage((MessageReceivedEvent) event);
        if(event instanceof GuildMemberRemoveEvent) memberQuick((GuildMemberRemoveEvent) event);
        if(event instanceof GuildJoinEvent) guildJoin((GuildJoinEvent) event);
    }

    private void onMessage(MessageReceivedEvent event) {

        if(event.getAuthor().isBot()) {
            return;
        }

        String message = event.getMessage().getContentDisplay();

        System.out.println(message);

    }

    private void memberQuick(GuildMemberRemoveEvent event) {
        Optional<PlayerEntity> player = playerRepository.findPlayerEntityByMemberid(event.getUser().getId());

//        if(player.isEmpty()) {
//
//            player.get();
//            playerRepository.save(player)
//
//        }

    }

    private void guildJoin(GuildJoinEvent event) {

        String guildId = event.getGuild().getId();

        try {

            schemaService.createSchema(guildId);

        } finally {
            TenantContext.clear();
        }
    }
}
