package com.bot.utils;

import net.dv8tion.jda.api.EmbedBuilder;

import java.awt.*;

public class Components {

    public EmbedBuilder notice(String hex, String description) {

        Color color =  Color.decode(hex);

        return new EmbedBuilder()
                .setColor(color)
                .setTitle("Informação")
                .setDescription(description);

    }

}
