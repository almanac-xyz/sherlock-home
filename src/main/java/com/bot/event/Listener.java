package com.bot.event;

import com.bot.entity.PlayerEntity;
import com.bot.repository.PlayerRepository;
import com.bot.service.SchemaService;
import com.bot.tenant.TenantContext;
import com.bot.utils.SchemaContext;
import net.dv8tion.jda.api.OnlineStatus;
import net.dv8tion.jda.api.events.GenericEvent;
import net.dv8tion.jda.api.events.guild.GuildJoinEvent;
import net.dv8tion.jda.api.events.guild.member.GuildMemberRemoveEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.events.user.update.UserUpdateOnlineStatusEvent;
import net.dv8tion.jda.api.hooks.EventListener;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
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
        if(event instanceof UserUpdateOnlineStatusEvent) monitorStatusMember((UserUpdateOnlineStatusEvent) event);
        if(event instanceof GuildMemberRemoveEvent) memberQuick((GuildMemberRemoveEvent) event);
        if(event instanceof GuildJoinEvent) guildJoin((GuildJoinEvent) event);
    }

    private void monitorStatusMember(UserUpdateOnlineStatusEvent event) {
        String guildId = event.getMember().getGuild().getId();
        new SchemaContext().setSchema(guildId);

        try {
            Optional<PlayerEntity> player = playerRepository.findPlayerEntityByMemberid(event.getMember().getId());
            boolean playerStatusDb = player.get().getStatus().equals(PlayerEntity.Status.OFF.toString()); // se falso return true

            System.out.println(player.get().toString());

            if(player.isEmpty()) {
                return;
            }

            //  Deixa player OFF
            if(event.getMember().getOnlineStatus().equals(OnlineStatus.OFFLINE) && !playerStatusDb) {
                PlayerEntity playerEntity = player.get();
                playerEntity.setStatus(PlayerEntity.Status.OFF.toString());
                playerEntity.setLastoffline(new Date());

                playerRepository.save(playerEntity);

                return;
            }

            //  Deixa player ONLINE novamente
            if(event.getMember().getOnlineStatus() != OnlineStatus.OFFLINE && playerStatusDb) {
                PlayerEntity playerEntity = player.get();
                playerEntity.setStatus(PlayerEntity.Status.ON.toString());
                playerEntity.setLastoffline(null);

                playerRepository.save(playerEntity);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            TenantContext.clear();
        }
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
