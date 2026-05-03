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
                "> Assim que concluir, digite **/pay-now** para confirmarmos."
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
                ">>> Digite **/pay-now** neste canal para liberar seu acesso na hora.",
                false
        );

        embedBuilder.setImage("attachment://qrcode.png");

        embedBuilder.setFooter("⇱  Leia do QR Code  •  Almanac");

        return embedBuilder;
    }

    public EmbedBuilder pendingPayment(String plan, String formatPrice) {
        EmbedBuilder embedBuilder = new EmbedBuilder();

        embedBuilder.setColor(Color.decode("#ff8c00"));
        embedBuilder.setAuthor("Sherlock Home • Pagamento Pendente");

        embedBuilder.setDescription(
                "```⏳ " + plan + " - AGUARDANDO PAGAMENTO\n```\n" +
                        "> Seu pagamento ainda **não foi confirmado**.\n" +
                        "> Finalize a compra para liberar o acesso imediatamente."
        );

        embedBuilder.setThumbnail("https://github.com/almanac-stack/img-pub/blob/main/IMG_9408.PNG?raw=true");

        embedBuilder.addField(
                "⚠️ Status",
                "Pagamento **não finalizado**",
                true
        );

        embedBuilder.addField(
                "◆ Plano Selecionado:",
                "**" + plan + "** — **" + formatPrice + "** /mês",
                true
        );

        embedBuilder.addField(
                "Como finalizar?",
                ">>> Complete o pagamento pelo link enviado anteriormente.\n" +
                        "Após a confirmação, seu acesso será **liberado automaticamente**.",
                false
        );

        embedBuilder.setFooter("🟡 pendente");

        return embedBuilder;
    }

    public EmbedBuilder paymentConfirmed(String plan, String formatPrice) {
        EmbedBuilder embedBuilder = new EmbedBuilder();

        embedBuilder.setColor(Color.decode("#00c853"));
        embedBuilder.setAuthor("Sherlock Home • Pagamento Confirmado");

        embedBuilder.setDescription(
                "```✅ " + plan + " - ATIVO\n```\n" +
                        "> Seu pagamento foi **confirmado com sucesso**.\n" +
                        "> Bem-vindo ao **Sherlock Home PRO** — acesso liberado."
        );

        embedBuilder.setThumbnail("https://github.com/almanac-stack/img-pub/blob/main/IMG_9408.PNG?raw=true");

        embedBuilder.addField(
                "✦ Plano Ativo",
                "**PRO** — **" + formatPrice + "** /mês",
                true
        );

        embedBuilder.addField(
                "📅 Validade",
                "**30 dias** a partir de hoje",
                true
        );

        embedBuilder.addField(
                "◆ Seus Benefícios:",
                "-  Métricas personalizadas\n" +
                        "-  Zero restrições\n" +
                        "-  Novidades em primeira mão",
                false
        );

        embedBuilder.addField(
                "📊 Acompanhe sua assinatura",
                ">>> Use **/status** a qualquer momento para conferir os detalhes do seu plano.",
                false
        );

        embedBuilder.setFooter("🟢 ativo");

        return embedBuilder;
    }

    public EmbedBuilder cancelledPayment(String plan, String formatPrice) {
        EmbedBuilder embedBuilder = new EmbedBuilder();

        embedBuilder.setColor(Color.decode("#ff3333"));
        embedBuilder.setAuthor("Sherlock Home • Pagamento Cancelado");

        embedBuilder.setDescription(
                "```❌ " + plan + " - CANCELADO\n```\n" +
                        "> Seu pagamento foi **cancelado** ou expirou sem confirmação.\n" +
                        "> Inicie um novo pagamento para garantir seu acesso."
        );

        embedBuilder.setThumbnail("https://github.com/almanac-stack/img-pub/blob/main/IMG_9408.PNG?raw=true");

        embedBuilder.addField(
                "✦ Plano",
                "**" + plan + "** — **" + formatPrice + "** /mês",
                true
        );

        embedBuilder.addField(
                "◆ Status",
                "Pagamento **não concluído**",
                true
        );

        embedBuilder.addField(
                "Deseja tentar novamente?",
                ">>> Use **/payment** para iniciar um novo pagamento e liberar seu acesso **imediatamente**.",
                false
        );

        embedBuilder.setFooter("🔴 cancelado");

        return embedBuilder;
    }

    public EmbedBuilder paymentError() {
        EmbedBuilder embedBuilder = new EmbedBuilder();

        embedBuilder.setColor(Color.decode("#6e6e6e"));
        embedBuilder.setAuthor("Sherlock Home • Erro no Pagamento");

        embedBuilder.setDescription(
                "```⚠️ ERRO - FALHA NA VERIFICAÇÃO\n```\n" +
                        "> Não foi possível verificar seu pagamento no momento.\n" +
                        "> Isso pode ser um problema temporário em nosso sistema."
        );

        embedBuilder.setThumbnail("https://github.com/almanac-stack/img-pub/blob/main/IMG_9408.PNG?raw=true");

        embedBuilder.addField(
                "⚙️ O que aconteceu?",
                "Houve uma falha na comunicação com a API de pagamento.",
                false
        );

        embedBuilder.addField(
                "📩 Entre em contato",
                ">>> Fale com o administrador para resolver manualmente.\nInforme seu **ID de transação** para agilizar o atendimento.",
                false
        );

        embedBuilder.setFooter("⚙️ erro interno");

        return embedBuilder;
    }
}
