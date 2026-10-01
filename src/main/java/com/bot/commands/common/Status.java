package com.bot.commands.common;

import com.bot.entity.ServerEntity;
import com.bot.entity.SubscriptionEntity;
import com.bot.repository.RoleRepository;
import com.bot.repository.ServerRepository;
import com.bot.repository.SubscriptionRepository;
import com.bot.utils.Components;
import com.bot.utils.SchemaContext;
import com.bot.utils.permissions.HasPermission;
import com.jagrosh.jdautilities.command.SlashCommand;
import com.jagrosh.jdautilities.command.SlashCommandEvent;
import net.dv8tion.jda.api.EmbedBuilder;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

public class Status extends SlashCommand {

    private final RoleRepository roleRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final ServerRepository serverRepository;

    public Status(RoleRepository roleRepository, SubscriptionRepository subscriptionRepository, ServerRepository serverRepository) {
        this.name = "status";
        this.help = "Shows the current subscription status of the bot on this server.";
        this.roleRepository = roleRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.serverRepository = serverRepository;
    }

    @Override
    protected void execute(SlashCommandEvent slashCommandEvent) {
        slashCommandEvent.deferReply(true).queue();

        String guildId = slashCommandEvent.getGuild().getId();
        new SchemaContext().setSchema(guildId);

        Components components = new Components();

        HasPermission hasPermission = new HasPermission(roleRepository, serverRepository, subscriptionRepository);

        if(hasPermission.hasPermissionCommand(slashCommandEvent) == false) {
            EmbedBuilder embed = components.notice("#FF0000", "You do not have permission to run this command.");
            slashCommandEvent.getHook().editOriginalEmbeds(embed.build()).queue();
            return;
        }

        Optional<ServerEntity> server = serverRepository.findServerEntityByGuildid(guildId);
        if (server.isEmpty()) {
            slashCommandEvent.getHook().editOriginal("Server not found.").queue();
            return;
        }

        Optional<SubscriptionEntity> subscriptionEntity = subscriptionRepository.findByServer(server.get());
        if (subscriptionEntity.isEmpty()) {
            slashCommandEvent.getHook().editOriginal("Subscription not found.").queue();
            return;
        }

        SubscriptionEntity subscription = subscriptionEntity.get();

        String timeLeft = null;
        LocalDateTime periodEnd = subscription.getCurrentperiodend();

        if (periodEnd != null) {
            LocalDateTime now = LocalDateTime.now();

            if (periodEnd.isAfter(now)) {
                Duration duration = Duration.between(now, periodEnd);
                long days = duration.toDays();
                long hours = duration.toHours() % 24;
                long minutes = duration.toMinutes() % 60;

                timeLeft = days + "d " + hours + "h " + minutes + "min";
            } else {
                timeLeft = "Encerrado";
            }
        }

        EmbedBuilder embed = components.subscriptionStatus(
                subscription.getStatus(),
                subscription.getCurrentperiodstart(),
                periodEnd,
                timeLeft
        );

        slashCommandEvent.getHook()
                .editOriginalEmbeds(embed.build())
                .queue();
    }
}