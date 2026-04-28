package com.bot.utils;

import com.bot.entity.PlayerEntity;
import com.bot.entity.ServerEntity;
import com.bot.mapper.PlayerMapper;
import com.bot.repository.PlayerRepository;
import com.bot.repository.ServerRepository;
import com.bot.tenant.TenantContext;
import com.jagrosh.jdautilities.command.Command;
import com.jagrosh.jdautilities.command.CommandEvent;
import net.dv8tion.jda.api.OnlineStatus;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

public class PresencePlayer {

    private final PlayerRepository playerRepository;
    private final ServerRepository serverRepository;
    protected final PlayerMapper playerMapper;

    public PresencePlayer(PlayerRepository playerRepository, ServerRepository serverRepository, PlayerMapper playerMapper) {
        this.playerRepository = playerRepository;
        this.serverRepository = serverRepository;
        this.playerMapper = playerMapper;
    }

    private void syncExistingMembers(Guild guild) {

        String guildId = guild.getId();
        new SchemaContext().setSchema(guildId);

        Date date = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        try {
            List<Member> members = guild.getMembers();
            Set<String> currentMemberIds = members.stream()
                    .map(m -> m.getUser().getId())
                    .collect(Collectors.toSet());

            Optional<ServerEntity> server = serverRepository.findServerEntityByGuildid(guildId);

            List<String> existingIds = playerRepository.findAllMemberId().get();
            Set<String> existingSet = new HashSet<>(existingIds);

            List<PlayerEntity> toSave = new ArrayList<>();
            for (Member member : members) {
                if(existingSet.contains(member.getUser().getId())) continue;

                String status = PlayerEntity.Status.ON.toString();

                if(member.getOnlineStatus().equals(OnlineStatus.OFFLINE)) {
                    status = PlayerEntity.Status.OFF.toString();
                }

                PlayerEntity playerEntity = new PlayerEntity();
                playerEntity.setMemberid(member.getUser().getId());
                playerEntity.setUsername(member.getUser().getName());
                playerEntity.setGuildname(member.getUser().isBot() ? "isBot" : member.getUser().getName());
                playerEntity.setStatus(status);
                playerEntity.setIsguildmembrer(true);
                playerEntity.setServer(server.get());
                toSave.add(playerEntity);

                if(toSave.size() == 500) {
                    playerRepository.saveAll(toSave);
                    toSave.clear();
                }
            }

            if(!toSave.isEmpty()) playerRepository.saveAll(toSave);

            List<String> leftMembersList = existingIds.stream()
                    .filter(id -> !currentMemberIds.contains(id))
                    .toList();

            if(!leftMembersList.isEmpty()) {
                playerRepository.markMembersAsLeft(leftMembersList);
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            TenantContext.clear();
        }
    }
}
