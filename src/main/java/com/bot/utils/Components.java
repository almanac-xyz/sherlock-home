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

    public EmbedBuilder pixPaymentEmbed(String amount, String txId) {
        EmbedBuilder embedBuilder = new EmbedBuilder();

        embedBuilder.setColor(Color.decode("#00c896"));
        embedBuilder.setAuthor("Sherlock Home • Pagamento PIX", null, "https://github.com/almanac-stack/img-pub/blob/main/IMG_9406.PNG?raw=true");

        embedBuilder.setDescription(
                "```💠 PAGAMENTO VIA PIX\n```\n" +
                "> Escaneie o **QR Code** abaixo com o app do seu banco.\n" +
                "> Assim que concluir, digite **!pago** para confirmarmos."
        );

        embedBuilder.setThumbnail("https://github.com/almanac-stack/img-pub/blob/main/IMG_9408.PNG?raw=true");

        embedBuilder.addField(
                "💰  Valor a pagar",
                amount,
                true
        );

        embedBuilder.addField(
                "🎯  Processamento",
                "Instantâneo • 24h por dia",
                true
        );

        embedBuilder.addField(
                "\u200B", "\u200B", false
        );

        embedBuilder.addField(
                "📋  ID da transação",
                "```" + txId + "```",
                false
        );

        embedBuilder.addField(
                "✅  Já pagou?",
                ">>> Digite **!pago** neste canal para liberar seu acesso na hora.",
                false
        );

        embedBuilder.setImage("attachment://qrcode.png");

        embedBuilder.setFooter("⇱  Leia do QR Code  •  Almanac");

        return embedBuilder;
    }
}
