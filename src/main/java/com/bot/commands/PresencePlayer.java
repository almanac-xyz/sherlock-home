package com.bot.commands;

import com.bot.entity.PlayerEntity;
import com.bot.entity.ServerEntity;
import com.bot.mapper.PlayerMapper;
import com.bot.repository.PlayerRepository;
import com.bot.repository.ServerRepository;
import com.bot.tenant.TenantContext;
import com.bot.utils.SchemaContext;
import com.jagrosh.jdautilities.command.Command;
import com.jagrosh.jdautilities.command.CommandEvent;
import net.dv8tion.jda.api.OnlineStatus;
import net.dv8tion.jda.api.entities.Member;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class PresencePlayer extends Command {

    private final PlayerRepository playerRepository;
    private final ServerRepository serverRepository;
    protected final PlayerMapper playerMapper;

    public PresencePlayer(PlayerRepository playerRepository, ServerRepository serverRepository, PlayerMapper playerMapper) {
        this.playerRepository = playerRepository;
        this.serverRepository = serverRepository;
        this.playerMapper = playerMapper;
        this.name = "presence";
    }

    @Override
    protected void execute(CommandEvent event) {

        String guildId = event.getGuild().getId();
        new SchemaContext().setSchema(guildId);

        Date date = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        System.out.println("Check presence " + dateFormat.format(date));

        try {

            List<Member> members = event.getGuild().getMembers();

            members.forEach(member -> {

                Optional<PlayerEntity> player = playerRepository.findPlayerEntityByMemberid(member.getUser().getId());

                // Cadastra player
                if(player.isEmpty()) {
                    Optional<ServerEntity> server = serverRepository.findServerEntityByGuildid(event.getGuild().getId());

                    String guildName = member.getUser().getName();

                    if(member.getUser().isBot()) {
                        guildName = "isBot";
                    }

                    PlayerEntity playerEntity = new PlayerEntity();
                    playerEntity.setMemberid(member.getUser().getId());
                    playerEntity.setUsername(member.getUser().getName());
                    playerEntity.setGuildname(guildName);
                    playerEntity.setStatus(PlayerEntity.Status.ON.toString());
                    playerEntity.setIsguildmembrer(true);
                    playerEntity.setServer(server.get());

                    playerRepository.save(playerEntity);

                    return;
                }

                //  Deixa player OFF
                if(member.getOnlineStatus().equals(OnlineStatus.OFFLINE)) {

                    PlayerEntity playerEntity = player.get();
                    playerEntity.setStatus(PlayerEntity.Status.OFF.toString());
                    playerEntity.setLastoffline(new Date());

                    playerRepository.save(playerEntity);

                    return;
                }

                boolean playerStatusDb = player.get().getStatus().equals(PlayerEntity.Status.OFF);

                //  Deixa player ONLINE novamente
                if((member.getOnlineStatus().equals(OnlineStatus.ONLINE) && playerStatusDb) ||
                        (member.getOnlineStatus().equals(OnlineStatus.IDLE) && playerStatusDb) ||
                        (member.getOnlineStatus().equals(OnlineStatus.INVISIBLE) && playerStatusDb) ||
                        (member.getOnlineStatus().equals(OnlineStatus.DO_NOT_DISTURB) && playerStatusDb) ||
                        (member.getOnlineStatus().equals(OnlineStatus.INVISIBLE) && playerStatusDb) ||
                        (member.getOnlineStatus().equals(OnlineStatus.UNKNOWN) && playerStatusDb)) {

                        PlayerEntity playerEntity = player.get();
                        playerEntity.setStatus(PlayerEntity.Status.ON.toString());
                        playerEntity.setLastoffline(null);

                        playerRepository.save(playerEntity);
                }

            });
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            TenantContext.clear();
        }
    }
}
