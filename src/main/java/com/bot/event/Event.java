package com.bot.event;

import java.util.Date;
import java.util.Optional;

import com.bot.entity.PlayerEntity;
import com.bot.entity.ServerEntity;
import com.bot.mapper.MethodMapper;
import com.bot.mapper.PlanMapper;
import com.bot.mapper.ServerMapper;
import com.bot.mapper.SubscriptionMapper;
import com.bot.repository.MethodRepository;
import com.bot.repository.PlanRepository;
import com.bot.repository.PlayerRepository;
import com.bot.repository.ServerRepository;
import com.bot.repository.SubscriptionRepository;
import com.bot.service.SchemaService;
import com.bot.tenant.TenantContext;
import com.bot.utils.LoggerTemplate;
import com.bot.utils.SchemaContext;
import com.bot.utils.SyncServer;

import net.dv8tion.jda.api.OnlineStatus;
import net.dv8tion.jda.api.events.GenericEvent;
import net.dv8tion.jda.api.events.guild.GuildJoinEvent;
import net.dv8tion.jda.api.events.guild.GuildReadyEvent;
import net.dv8tion.jda.api.events.guild.member.GuildMemberJoinEvent;
import net.dv8tion.jda.api.events.guild.member.GuildMemberRemoveEvent;
import net.dv8tion.jda.api.events.interaction.ModalInteractionEvent;
import net.dv8tion.jda.api.events.user.update.UserUpdateOnlineStatusEvent;
import net.dv8tion.jda.api.hooks.EventListener;

public class Event implements EventListener {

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

    LoggerTemplate loggerTemplate = new LoggerTemplate();

    public Event(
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
        if(event instanceof GuildMemberJoinEvent) guildMemberJoinEvent((GuildMemberJoinEvent) event);
        if(event instanceof ModalInteractionEvent) onModalInteraction((ModalInteractionEvent) event);
    }

    private void onModalInteraction(ModalInteractionEvent event) {

        if(event.getModalId().equals("register-email-modal")) {
            String email = event.getValue("email-input").getAsString();

            if (!email.matches("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$")) {
                event.reply("Email inválido, tente novamente.").setEphemeral(true).queue();
                return;
            }

            String guildId = event.getGuild().getId();
            new SchemaContext().setSchema(guildId);

            Optional<ServerEntity> server = serverRepository.findServerEntityByGuildid(event.getGuild().getId());

            if(server.isEmpty()) return;

            ServerEntity serverEntity = server.get();
            serverEntity.setEmail(email);
            serverRepository.save(serverEntity);

            event.reply("Email registrado com sucesso: " + email).setEphemeral(true).queue();
        }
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

    private void guildMemberJoinEvent(GuildMemberJoinEvent event) {
        String guildId = event.getMember().getGuild().getId();
        new SchemaContext().setSchema(guildId);

        Optional<PlayerEntity> player = playerRepository.findPlayerEntityBymemberid(event.getMember().getId());

        if(player.isPresent()) {

            PlayerEntity playerEntity = player.get();
            playerEntity.setStatus(PlayerEntity.Status.ON.toString());
            playerEntity.setJoinedserver(new Date());
            playerEntity.setIsguildmembrer(true);

            playerRepository.save(playerEntity);
            return;
        }

        Optional<ServerEntity> server = serverRepository.findServerEntityByGuildid(guildId);
        PlayerEntity playerEntity = new PlayerEntity();

        playerEntity.setMemberid(event.getMember().getId());
        playerEntity.setUsername(event.getMember().getUser().getName());
        playerEntity.setGuildname(event.getUser().isBot() ? "isBot" : event.getMember().getUser().getGlobalName());
        playerEntity.setStatus(PlayerEntity.Status.ON.toString());
        playerEntity.setIsguildmembrer(true);
        playerEntity.setServer(server.get());

        playerRepository.save(playerEntity);

        loggerTemplate.playerJoin(event);
    }

    // Quando ligar o bot
    private void guildReadyEvent(GuildReadyEvent event) {
        String guildId = event.getGuild().getId();
        new SchemaContext().setSchema(guildId);

        try {
            SyncServer presencePlayer = new SyncServer(playerRepository, serverRepository, serverMapper, planRepository, planMapper, methodRepository, methodMapper, subscriptionRepository, subscriptionMapper, resendKey, resendFrom, resendTo);
            presencePlayer.syncExistingMembers(event.getGuild());
            loggerTemplate.guildReady(event.getGuild());
        } finally {
            TenantContext.clear();
        }
    }

    // Monitorar status
    private void monitorStatusMember(UserUpdateOnlineStatusEvent event) {
        String guildId = event.getMember().getGuild().getId();
        new SchemaContext().setSchema(guildId);

        try {
            Optional<PlayerEntity> player = playerRepository.findPlayerEntityBymemberid(event.getMember().getId());
            boolean playerStatusDb = player.get().getStatus().equals(PlayerEntity.Status.OFF.toString()); // se falso return true

            if(player.isEmpty()) {
                return;
            }

            //  Deixa player OFF
            if(event.getMember().getOnlineStatus().equals(OnlineStatus.OFFLINE) && !playerStatusDb) {
                PlayerEntity playerEntity = player.get();
                playerEntity.setStatus(PlayerEntity.Status.OFF.toString());
                playerEntity.setLastoffline(new Date());

                playerRepository.save(playerEntity);
                loggerTemplate.statusUpdate(PlayerEntity.Status.ON.toString(), PlayerEntity.Status.OFF.toString(), event);
                return;
            }

            //  Deixa player ONLINE novamente
            if(event.getMember().getOnlineStatus() != OnlineStatus.OFFLINE && playerStatusDb) {
                PlayerEntity playerEntity = player.get();
                playerEntity.setStatus(PlayerEntity.Status.ON.toString());
                playerEntity.setLastoffline(null);

                playerRepository.save(playerEntity);
                loggerTemplate.statusUpdate(PlayerEntity.Status.OFF.toString(), PlayerEntity.Status.ON.toString(), event);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            TenantContext.clear();
        }
    }

    // Quando membro sair
    private void memberQuick(GuildMemberRemoveEvent event) {
        String guildId = event.getMember().getGuild().getId();
        new SchemaContext().setSchema(guildId);

        Optional<PlayerEntity> player = playerRepository.findPlayerEntityBymemberid(event.getMember().getId());

        if(player.isPresent()) {

            PlayerEntity playerEntity = player.get();
            playerEntity.setStatus(PlayerEntity.Status.OFF.toString());
            playerEntity.setLeftserver(new Date());
            playerEntity.setIsguildmembrer(false);

            playerRepository.save(playerEntity);

        }

        loggerTemplate.playerRemove(event);
    }

}
