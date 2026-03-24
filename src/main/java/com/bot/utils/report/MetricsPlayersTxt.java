package com.bot.utils.report;

import com.bot.entity.ServerEntity;
import com.bot.entity.SubscriptionEntity;
import com.bot.repository.PlayerRepository;
import com.bot.repository.ServerRepository;
import com.bot.repository.SubscriptionRepository;
import com.bot.utils.Components;
import com.bot.utils.SchemaContext;
import com.bot.utils.filter.FilterOff;
import com.jagrosh.jdautilities.command.SlashCommand;
import com.jagrosh.jdautilities.command.SlashCommandEvent;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.utils.FileUpload;

import java.awt.*;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;

public class MetricsPlayersTxt extends SlashCommand {

    public final PlayerRepository playerRepository;
    private final ServerRepository serverRepository;
    public final SubscriptionRepository subscriptionRepository;

    public MetricsPlayersTxt(PlayerRepository playerRepository, ServerRepository serverRepository, SubscriptionRepository subscriptionRepository) {
        this.name = "metrics-txt";
        this.playerRepository = playerRepository;
        this.serverRepository = serverRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    @Override
    protected void execute(SlashCommandEvent slashCommandEvent) {
        String guildId = slashCommandEvent.getGuild().getId();
        new SchemaContext().setSchema(guildId);

        Optional<ServerEntity> server = serverRepository.findServerEntityByGuildid(slashCommandEvent.getGuild().getId());

        Optional<SubscriptionEntity> subscription = subscriptionRepository.findSubscriptionEntitiesByServer_Id(server.get().getId());

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime end = subscription.get().getCurrentperiodend();

        Integer pricePro = subscription.get().getPlan().getPrice();

        Locale localBrasil = new Locale("pt", "BR");
        String formatPricePro = NumberFormat.getCurrencyInstance(localBrasil).format(pricePro / 100.0);

        // Valido se o TRIAL venceu
        if(subscription.get().getStatus().equals(SubscriptionEntity.Status.TRIAL) && now.isAfter(end)) {
            Components components = new Components();
            EmbedBuilder embedBuilder = components.expiredSubscription("TRIAL", formatPricePro);

            slashCommandEvent.replyEmbeds(embedBuilder.build()).setEphemeral(true).queue();
            return;
        }

        // Valido se o PRO venceu ou se Status = EXPIRED
        if((subscription.get().getStatus().equals(SubscriptionEntity.Status.ACTIVE) || (subscription.get().getStatus().equals(SubscriptionEntity.Status.EXPIRED))) && now.isAfter(end)) {

            if(subscription.get().getStatus().equals(SubscriptionEntity.Status.ACTIVE)) {
                Optional<SubscriptionEntity> subscriptionPro = subscriptionRepository.findSubscriptionEntitiesByServer_Id(server.get().getId());

                SubscriptionEntity subscriptionEntity = subscriptionPro.get();
                subscriptionEntity.setStatus(SubscriptionEntity.Status.EXPIRED);
                subscriptionRepository.save(subscriptionEntity);
            }

            Components components = new Components();
            EmbedBuilder embedBuilder = components.expiredSubscription("PRO", formatPricePro);

            slashCommandEvent.replyEmbeds(embedBuilder.build()).setEphemeral(true).queue();
            return;
        }

        // Valida se foi cancelado
        if(subscription.get().getStatus().equals(SubscriptionEntity.Status.CANCELED)) {
            Components components = new Components();
            EmbedBuilder embedBuilder = components.expiredSubscription("PRO", formatPricePro);

            slashCommandEvent.replyEmbeds(embedBuilder.build()).setEphemeral(true).queue();
            return;
        }

        // <- Se está pago ->
        FilterOff filterOff = new FilterOff(playerRepository);

        try {
            String temDir = System.getProperty("java.io.tmpdir");
            File file = new File(temDir + "metrics.txt");

            FileWriter fileWriter = new FileWriter(file);
            BufferedWriter bufferedWriter = new BufferedWriter(fileWriter);

            // Arquivo para escrever
            String teste = gerarMetricas(
                    slashCommandEvent.getGuild().getName(),
                    now.toString(),
                    filterOff.thirtyDayOff(),
                    filterOff.fifteenDayOff(),
                    filterOff.fiveDayOff()
            );

            bufferedWriter.write(teste);

            bufferedWriter.close();

            slashCommandEvent.getChannel().sendFiles(FileUpload.fromData(file, "metrics.txt")).queue();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    public String gerarMetricas(String guildName, String data, StringBuffer thirtyDayOff, StringBuffer fifteenDayOff, StringBuffer fiveDayOff) {
        return """
       
                ╔═══════════════════════════════════════════════════════════════════════════════╗
                ║                         📊 ALMANAC • INACTIVITY REPORT                        ║
                ╠═══════════════════════════════════════════════════════════════════════════════╣
                ║ 🌐 Servidor : %s                                                              ║
                ║ 🕒 Gerado em: %s                                                              ║
                ╚═══════════════════════════════════════════════════════════════════════════════╝
                
                ┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓
                ┃ 👥 SAIU DO ROLÊ                                                               ┃
                ┡━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┩
                ┃ USERNAME            │ SERVIDOR           │ ÚLTIMO ACESSO       │ STATUS       ┃
                ┣━━━━━━━━━━━━━━━━━━━━━┿━━━━━━━━━━━━━━━━━━━━┿━━━━━━━━━━━━━━━━━━━━━┿━━━━━━━━━━━━━━┫
                ┗━━━━━━━━━━━━━━━━━━━━━┷━━━━━━━━━━━━━━━━━━━━┷━━━━━━━━━━━━━━━━━━━━━┷━━━━━━━━━━━━━━┛
                
                ┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓
                ┃ 👥 MEMBROS OFFLINE (+30 DIAS)                                                 ┃
                ┡━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┩
                ┃ USERNAME            │ SERVIDOR           │ ÚLTIMO ACESSO       │ STATUS       ┃
                ┣━━━━━━━━━━━━━━━━━━━━━┿━━━━━━━━━━━━━━━━━━━━┿━━━━━━━━━━━━━━━━━━━━━┿━━━━━━━━━━━━━━┫\n%s
                ┗━━━━━━━━━━━━━━━━━━━━━┷━━━━━━━━━━━━━━━━━━━━┷━━━━━━━━━━━━━━━━━━━━━┷━━━━━━━━━━━━━━┛
                
                ┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓
                ┃ 👥 MEMBROS OFFLINE (+15 DIAS)                                                 ┃
                ┡━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┩
                ┃ USERNAME            │ SERVIDOR           │ ÚLTIMO ACESSO       │ STATUS       ┃
                ┣━━━━━━━━━━━━━━━━━━━━━┿━━━━━━━━━━━━━━━━━━━━┿━━━━━━━━━━━━━━━━━━━━━┿━━━━━━━━━━━━━━┫\n%s
                ┗━━━━━━━━━━━━━━━━━━━━━┷━━━━━━━━━━━━━━━━━━━━┷━━━━━━━━━━━━━━━━━━━━━┷━━━━━━━━━━━━━━┛
                
                ┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓
                ┃ 👥 MEMBROS OFFLINE (+05 DIAS)                                                 ┃
                ┡━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┩
                ┃ USERNAME            │ SERVIDOR           │ ÚLTIMO ACESSO       │ STATUS       ┃
                ┣━━━━━━━━━━━━━━━━━━━━━┿━━━━━━━━━━━━━━━━━━━━┿━━━━━━━━━━━━━━━━━━━━━┿━━━━━━━━━━━━━━┫\n%s
                ┗━━━━━━━━━━━━━━━━━━━━━┷━━━━━━━━━━━━━━━━━━━━┷━━━━━━━━━━━━━━━━━━━━━┷━━━━━━━━━━━━━━┛
                
                ┌──────────────── SYSTEM STATUS ────────────────┐
                │ Scan Result : COMPLETE                        │
                │ Activity AI : ENABLED                         │
                │ Data Sync   : OK                              │
                └──────────────────────────────────────────────┘
                
                ╔═══════════════════════════════════════════════════════════════════════════════╗
                ║  ⚙️ Almanac Metrics Engine • Premium Analytics View                           ║
                ╚═══════════════════════════════════════════════════════════════════════════════╝
                
          """.formatted(guildName, data, thirtyDayOff, fifteenDayOff, fiveDayOff);
    }
}
