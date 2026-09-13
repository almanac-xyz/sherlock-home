package com.bot.commands;

import com.bot.utils.Components;
import com.bot.utils.SchemaContext;
import com.jagrosh.jdautilities.command.SlashCommand;
import com.jagrosh.jdautilities.command.SlashCommandEvent;
import net.dv8tion.jda.api.EmbedBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class Version extends SlashCommand {

    private final String version;

    public Version(
            @Value("bot.version") String version
    ) {
        this.name = "version";
        this.version = version;
    }

    @Override
    protected void execute(SlashCommandEvent slashCommandEvent) {
        slashCommandEvent.deferReply(true).queue();

        String guildId = slashCommandEvent.getGuild().getId();
        new SchemaContext().setSchema(guildId);

        Components components = new Components();

        EmbedBuilder embed = components.notice("#FFDE21", "version: " + version);
        slashCommandEvent.getHook()
                .editOriginalEmbeds(embed.build())
                .queue();
    }
}
