package com.bot.utils.permissions;

import com.bot.entity.RoleEntity;
import com.bot.entity.ServerEntity;
import com.bot.entity.SubscriptionEntity;
import com.bot.repository.RoleRepository;
import com.bot.repository.ServerRepository;
import com.bot.repository.SubscriptionRepository;
import com.bot.utils.Components;
import com.jagrosh.jdautilities.command.SlashCommandEvent;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Role;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

public class HasPermission {

    private final RoleRepository roleRepository;
    private final ServerRepository serverRepository;
    private final SubscriptionRepository subscriptionRepository;

    public HasPermission(RoleRepository roleRepository, ServerRepository serverRepository, SubscriptionRepository subscriptionRepository) {
        this.roleRepository = roleRepository;
        this.serverRepository = serverRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    public boolean hasPermissionCommand(SlashCommandEvent slashCommandEvent) {
        // Bloquear membros que não tem role para executar comando no bot
        List<Role> memberRoles =  slashCommandEvent.getMember().getRoles();

        List<RoleEntity> roles = roleRepository.findAll();

        AtomicBoolean valid = new AtomicBoolean(false);
        for (Role role : memberRoles) {
            roles.stream().forEach(i -> {
                if(i.getRoleid().equals(role.getId())) {
                    valid.set(true);
                }
            });
        }

        IsAdm isAdm = new IsAdm();

        if(valid.get() == false && !isAdm.isAdmin(slashCommandEvent.getMember())) {
            return false;
        }
        return true;
    }

    public boolean hasPlanRight (SlashCommandEvent slashCommandEvent) {
        Optional<ServerEntity> server = serverRepository.findServerEntityByGuildid(slashCommandEvent.getGuild().getId());
        Optional<SubscriptionEntity> subscription = subscriptionRepository.findByServer(server.get());

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime end = subscription.get().getCurrentperiodend();

        Integer pricePro = subscription.get().getPlan().getPrice();

        Locale localBrasil = new Locale("pt", "BR");
        String formatPricePro = NumberFormat.getCurrencyInstance(localBrasil).format(pricePro / 100.0);

        Components components = new Components();

        // Valida se o TRIAL venceu
        if(subscription.get().getStatus().equals(SubscriptionEntity.Status.TRIAL) && now.isAfter(end)) {
            EmbedBuilder embedBuilder = components.expiredSubscription("TRIAL", formatPricePro);

            slashCommandEvent.getHook().editOriginalEmbeds(embedBuilder.build()).queue();
            return false;
        }

        // Valida se o PRO venceu ou se Status = EXPIRED
        if((subscription.get().getStatus().equals(SubscriptionEntity.Status.ACTIVE) || (subscription.get().getStatus().equals(SubscriptionEntity.Status.EXPIRED))) && now.isAfter(end)) {

            if(subscription.get().getStatus().equals(SubscriptionEntity.Status.ACTIVE)) {
                Optional<SubscriptionEntity> subscriptionPro = subscriptionRepository.findByServer(server.get());

                SubscriptionEntity subscriptionEntity = subscriptionPro.get();
                subscriptionEntity.setStatus(SubscriptionEntity.Status.EXPIRED);
                subscriptionRepository.save(subscriptionEntity);
            }

            EmbedBuilder embedBuilder = components.expiredSubscription("PRO", formatPricePro);

            slashCommandEvent.getHook().editOriginalEmbeds(embedBuilder.build()).queue();
            return false;
        }

        // Valida se foi cancelado
        if(subscription.get().getStatus().equals(SubscriptionEntity.Status.CANCELED)) {
            EmbedBuilder embedBuilder = components.expiredSubscription("PRO", formatPricePro);

            slashCommandEvent.getHook().editOriginalEmbeds(embedBuilder.build()).queue();
            return false;
        }

        return true;
    }
}
