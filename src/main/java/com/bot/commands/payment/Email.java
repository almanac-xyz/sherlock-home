package com.bot.commands.payment;

import com.bot.entity.ServerEntity;
import com.bot.repository.RoleRepository;
import com.bot.repository.ServerRepository;
import com.bot.repository.SubscriptionRepository;
import com.bot.utils.Components;
import com.bot.utils.SchemaContext;
import com.bot.utils.permissions.HasPermission;
import com.jagrosh.jdautilities.command.SlashCommand;
import com.jagrosh.jdautilities.command.SlashCommandEvent;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.components.Component;
import net.dv8tion.jda.api.components.ModalTopLevelComponent;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.label.Label;
import net.dv8tion.jda.api.components.textdisplay.TextDisplay;
import net.dv8tion.jda.api.components.textinput.TextInput;
import net.dv8tion.jda.api.components.textinput.TextInputStyle;
import net.dv8tion.jda.api.interactions.modals.ModalInteraction;
import net.dv8tion.jda.api.modals.Modal;

import java.util.List;
import java.util.Optional;

public class Email extends SlashCommand {

    private final RoleRepository roleRepository;
    private final ServerRepository serverRepository;
    private final SubscriptionRepository subscriptionRepository;

    public Email(RoleRepository roleRepository, ServerRepository serverRepository, SubscriptionRepository subscriptionRepository) {
        this.name = "register-email-server";
        this.roleRepository = roleRepository;
        this.serverRepository = serverRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    @Override
    protected void execute(SlashCommandEvent slashCommandEvent) {
        String guildId = slashCommandEvent.getGuild().getId();
        new SchemaContext().setSchema(guildId);

        HasPermission hasPermission = new HasPermission(roleRepository, serverRepository, subscriptionRepository);

        if(hasPermission.hasPermissionCommand(slashCommandEvent) == false) {
            Components components = new Components();
            EmbedBuilder embed = components.notice("#FF0000", "Você não tem permissão para executar esse comando.");
            slashCommandEvent.getHook().editOriginalEmbeds(embed.build()).queue();
            return;
        }

        TextInput emailInput = TextInput.create("email-input", TextInputStyle.SHORT)
                .setPlaceholder("exemplo@gmail.com")
                .setRequired(true)
                .setMinLength(5)
                .setMaxLength(100)
                .build();

        Modal modal = Modal.create("register-email-modal", "Registrar Email")
                .addComponents(Label.of("Email", emailInput))
                .build();

        slashCommandEvent.replyModal(modal).queue();

    }
}
