package com.bot.commands;

import com.bot.dto.request.PlayerCreateReqDto;
import com.bot.entity.PlayerEntity;
import com.bot.entity.ServerEntity;
import com.bot.mapper.PlayerMapper;
import com.bot.repository.PlayerRepository;
import com.bot.repository.ServerRepository;
import com.jagrosh.jdautilities.command.Command;
import com.jagrosh.jdautilities.command.CommandEvent;
import jdk.swing.interop.SwingInterOpUtils;
import net.dv8tion.jda.api.OnlineStatus;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.guild.member.GenericGuildMemberEvent;
import net.dv8tion.jda.api.utils.cache.MemberCacheView;

import javax.swing.text.html.Option;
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

        String serverId = event.getGuild().getId();

        Date date = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        System.out.println("Check presence " + dateFormat.format(date));

        try {

            List<Member> members = event.getGuild().getMembers();

            members.forEach(member -> {

                Optional<PlayerEntity> player = playerRepository.findPlayerEntityByMemberid(member.getId());

                if(player.isEmpty()) {
                    Optional<ServerEntity> server = serverRepository.findServerEntityByGuildid(event.getGuild().getId());

                    String guildName = member.getUser().getName();

                    if(member.getUser().isBot()) {
                        guildName = "isBot";
                    }

                    PlayerCreateReqDto playerCreateReqDto = new PlayerCreateReqDto(
                            member.getId(),
                            member.getUser().getName(),
                            member.getUser().getGlobalName(),
                            PlayerEntity.Status.ON,
                            true,
                            server.get()
                    );
                    PlayerEntity playerEntity = playerMapper.toEntity(playerCreateReqDto);

                    playerRepository.save(playerEntity);

                    player = Optional.of(playerEntity);
                }

                if(member.getOnlineStatus().equals(OnlineStatus.OFFLINE) && player.get().getStatus().equals(PlayerEntity.Status.ON)) {

                    PlayerEntity playerEntity = player.get();
                    playerEntity.setStatus(PlayerEntity.Status.OFF);
                    playerEntity.setLastoffline(new Date());

                    playerRepository.save(playerEntity);

                }

            });

            System.out.println(event.getGuild().getMembers());

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
