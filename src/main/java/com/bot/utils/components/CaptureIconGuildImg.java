package com.bot.utils.components;

import com.jagrosh.jdautilities.command.SlashCommandEvent;
import org.openpdf.text.Image;

import java.io.IOException;
import java.net.URL;


public class CaptureIconGuildImg {

    public Image captureIconGuildImg(SlashCommandEvent slashCommandEvent) throws IOException {
        Image guildIcon;

        String iconUrl = slashCommandEvent.getGuild().getIconUrl();

        if(iconUrl != null) {
            iconUrl = iconUrl.replace(".webp", ".png") + "?size=128";
            guildIcon = Image.getInstance(new URL(iconUrl));
            guildIcon.scaleToFit(48, 48);
            return guildIcon;
        }

        Image defaultIcon = Image.getInstance(new URL("https://github.com/almanac-xyz/img-pub/blob/main/IMG_9405.PNG?raw=true"));
        defaultIcon.scaleToFit(48, 48);
        return defaultIcon;
    }

}
