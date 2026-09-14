package com.bot.utils;

import com.bot.entity.PlayerEntity;
import com.bot.repository.PlayerRepository;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.events.guild.GuildReadyEvent;
import net.dv8tion.jda.api.events.guild.member.GuildMemberJoinEvent;
import net.dv8tion.jda.api.events.guild.member.GuildMemberRemoveEvent;
import net.dv8tion.jda.api.events.user.update.UserUpdateOnlineStatusEvent;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.stream.Collectors;

public class LoggerTemplate {
    private static final org.slf4j.Logger logger = LoggerFactory.getLogger(LoggerTemplate.class);

    public LoggerTemplate() {
    }

    public void statusUpdate (String oldStatus, String newStatus, UserUpdateOnlineStatusEvent event) {
        logger.info(
                "\uD83D\uDFE2 [STATUS UPDATE] Status: {} -> {} | Guild: '{}' (ID: {}) | Member: {} (ID: {}) Image: {}",
                oldStatus,
                newStatus,
                event.getGuild().getName(),
                event.getGuild().getId(),
                event.getUser().getName(),
                event.getUser().getId(),
                event.getUser().getAvatarUrl()
        );

    }

    public void statusResolve(String oldStatus, String newStatus, Member member) {
        logger.info(
                "\uD83D\uDFE1 [STATUS RESOLVE] Status: DB {} -> Guild {} | Guild: '{}' (ID: {}) | Member: {} (ID: {}) Image: {}",
                oldStatus,
                newStatus,
                member.getGuild().getName(),
                member.getGuild().getId(),
                member.getUser().getName(),
                member.getUser().getId(),
                member.getUser().getAvatarUrl()
        );
    }

    public void playerRemove(GuildMemberRemoveEvent event) {
        Member member = event.getMember();

        String roles = (member != null)
                ? member.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.joining(", "))
                : "N/A (member not cached)";

        logger.info(
                "\uD83D\uDD34 [MEMBER LEAVE] User: {} (ID: {}) | Guild: '{}' (ID: {}) | Members left: {} | Roles: [{}] | Image: {}",
                event.getUser().getName(),
                event.getUser().getId(),
                event.getGuild().getName(),
                event.getGuild().getId(),
                event.getGuild().getMemberCount(),
                roles,
                event.getUser().getAvatarUrl()
        );
    }

    public void playerJoin(GuildMemberJoinEvent event) {
        Member member = event.getMember();

        logger.info(
                "\uD83D\uDFE2 [MEMBER JOIN] User: {} (ID: {}) | Guild: '{}' (ID: {}) | Total members: {} | Account created: {} | Image: {}",
                member.getUser().getName(),
                member.getUser().getId(),
                event.getGuild().getName(),
                event.getGuild().getId(),
                event.getGuild().getMemberCount(),
                member.getUser().getTimeCreated(),
                member.getUser().getAvatarUrl()
        );
    }

    public void guildReady(Guild guild) {
        String guildId = guild.getId();

        logger.info(
                "\uD83D\uDFE2 [GUILD READY] Guild: '{}' (ID: {}) | Total members: {} | Owner ID: {} | Boost tier: {} | Image: {}",
                guild.getName(),
                guildId,
                guild.getMemberCount(),
                guild.getOwnerId(),
                guild.getBoostTier(),
                guild.getIconUrl()
        );
    }
}
