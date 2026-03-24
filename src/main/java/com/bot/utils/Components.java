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

    public EmbedBuilder expiredSubscription(String plan,  String formatPricePro) {
        EmbedBuilder embedBuilder = new EmbedBuilder();

        embedBuilder.setColor(Color.decode("#ffd900"));
        embedBuilder.setAuthor("Sherlock Home • Assinatura Expirada");

        embedBuilder.setDescription(
                "```\uD83D\uDD0E " + plan + " - ENCERRADO\n```\n" +
                        "> Sua experiência com o Sherlock Home foi pausada.\n" +
                        "> Faça upgrade e volte **imediatamente.**"
        );

        embedBuilder.setThumbnail("https://github.com/almanac-stack/img-pub/blob/main/IMG_9408.PNG?raw=true");

        embedBuilder.addField(
                    "✦ PRO",
                "**" + formatPricePro + "** /mês",
                true
        );

        embedBuilder.addField(
                "◆  Benefícios:",
                "-  Métricas personalizadas\n" +
                        "-  Zero restrições\n" +
                        "-  Novidades em primeira mão",
                true
        );

        embedBuilder.addField(
                "Pronto para voltar?",
                ">>> Use **/payment** e assine **agora mesmo** — acesso liberado na hora.",
                false
        );

        embedBuilder.setFooter("\uD83D\uDD34 expirado");

        return embedBuilder;
    }

}
