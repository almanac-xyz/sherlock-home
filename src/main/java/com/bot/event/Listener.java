package com.bot.event;

import com.bot.entity.PlayerEntity;
import com.bot.mapper.MethodMapper;
import com.bot.mapper.PlanMapper;
import com.bot.mapper.ServerMapper;
import com.bot.mapper.SubscriptionMapper;
import com.bot.repository.*;
import com.bot.service.SchemaService;
import com.bot.tenant.TenantContext;
import com.bot.utils.SyncServer;
import com.bot.utils.SchemaContext;
import net.dv8tion.jda.api.OnlineStatus;
import net.dv8tion.jda.api.events.GenericEvent;
import net.dv8tion.jda.api.events.guild.GuildJoinEvent;
import net.dv8tion.jda.api.events.guild.GuildReadyEvent;
import net.dv8tion.jda.api.events.guild.member.GuildMemberRemoveEvent;
import net.dv8tion.jda.api.events.user.update.UserUpdateOnlineStatusEvent;
import net.dv8tion.jda.api.hooks.EventListener;
import org.springframework.beans.factory.annotation.Value;

import java.util.Date;
import java.util.Optional;

public class Listener implements EventListener {

    private final PlayerRepository playerRepository;
    private final SchemaService schemaService;
    private final ServerRepository serverRepository;
    private final ServerMapper serverMapper;
    private final PlanRepository planRepository;
    private final PlanMapper planMapper;
    private final MethodRepository methodRepository;
    private final MethodMapper methodMapper;
    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionMapper subscriptionMapper;

    private final String resendKey;
    private final String resendFrom;
    private final String resendTo;

    public Listener(
            PlayerRepository playerRepository,
            SchemaService schemaService,
            ServerRepository serverRepository,
            ServerMapper serverMapper,
            PlanRepository planRepository,
            PlanMapper planMapper,
            MethodRepository methodRepository,
            MethodMapper methodMapper,
            SubscriptionRepository subscriptionRepository,
            SubscriptionMapper subscriptionMapper,
            String resendKey,
            String resendFrom,
            String resendTo
    ) {
        this.playerRepository = playerRepository;
        this.schemaService = schemaService;
        this.serverRepository = serverRepository;
        this.serverMapper = serverMapper;
        this.planRepository = planRepository;
        this.planMapper = planMapper;
        this.methodRepository = methodRepository;
        this.methodMapper = methodMapper;
        this.subscriptionRepository = subscriptionRepository;
        this.subscriptionMapper = subscriptionMapper;
        this.resendKey = resendKey;
        this.resendFrom = resendFrom;
        this.resendTo = resendTo;
    }

    @Override
    public void onEvent(GenericEvent event) {
        System.out.println("Listening events");
        if(event instanceof GuildReadyEvent) guildReadyEvent((GuildReadyEvent) event);
        if(event instanceof UserUpdateOnlineStatusEvent) monitorStatusMember((UserUpdateOnlineStatusEvent) event);
        if(event instanceof GuildMemberRemoveEvent) memberQuick((GuildMemberRemoveEvent) event);
        if(event instanceof GuildJoinEvent) guildJoin((GuildJoinEvent) event);
    }

    // Quando bot entrar
    private void guildJoin(GuildJoinEvent event) {
        String guildId = event.getGuild().getId();

        try {
            schemaService.createSchema(guildId);

            SyncServer presencePlayer = new SyncServer(playerRepository, serverRepository, serverMapper, planRepository, planMapper, methodRepository, methodMapper, subscriptionRepository, subscriptionMapper, resendKey, resendFrom, resendTo);
            presencePlayer.registerServer(event.getGuild());
            presencePlayer.syncExistingMembers(event.getGuild());
        } finally {
            TenantContext.clear();
        }
    }

    // Quando ligar o bot
    private void guildReadyEvent(GuildReadyEvent event) {
        String guildId = event.getGuild().getId();
        new SchemaContext().setSchema(guildId);

        try {
            SyncServer presencePlayer = new SyncServer(playerRepository, serverRepository, serverMapper, planRepository, planMapper, methodRepository, methodMapper, subscriptionRepository, subscriptionMapper, resendKey, resendFrom, resendTo);
            presencePlayer.syncExistingMembers(event.getGuild());
        } finally {
            TenantContext.clear();
        }
    }

    // Monitorar status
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

    // Quando membro sair
    private void memberQuick(GuildMemberRemoveEvent event) {
        Optional<PlayerEntity> player = playerRepository.findPlayerEntityByMemberid(event.getUser().getId());

//        if(player.isEmpty()) {
//
//            player.get();
//            playerRepository.save(player)
//
//        }

    }

}
