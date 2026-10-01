package com.bot.commands.common;

import com.bot.utils.Components;
import com.jagrosh.jdautilities.command.SlashCommand;
import com.jagrosh.jdautilities.command.SlashCommandEvent;
import net.dv8tion.jda.api.EmbedBuilder;

public class Help extends SlashCommand {
    public Help() {
        this.name = "help";
        this.help = "Shows all available commands and what each one does.";
    }

    @Override
    protected void execute(SlashCommandEvent slashCommandEvent) {
        slashCommandEvent.deferReply(true).queue();

        Components components = new Components();
        EmbedBuilder embed = components.helpEmbed();

        slashCommandEvent.getHook()
                .editOriginalEmbeds(embed.build())
                .queue();
    }
}
