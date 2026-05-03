package com.bot.commands.audit;

import com.bot.entity.RoleEntity;
import com.bot.entity.ServerEntity;
import com.bot.entity.SubscriptionEntity;
import com.bot.repository.PlayerRepository;
import com.bot.repository.RoleRepository;
import com.bot.repository.ServerRepository;
import com.bot.repository.SubscriptionRepository;
import com.bot.utils.Components;
import com.bot.utils.Permissions;
import com.bot.utils.SchemaContext;
import com.bot.utils.filter.FilterInativos;
import com.jagrosh.jdautilities.command.SlashCommand;
import com.jagrosh.jdautilities.command.SlashCommandEvent;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.utils.FileUpload;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

public class MembrosInativos extends SlashCommand {

    public final PlayerRepository playerRepository;
    private final ServerRepository serverRepository;
    public final SubscriptionRepository subscriptionRepository;
    public final RoleRepository roleRepository;

    public MembrosInativos(PlayerRepository playerRepository, ServerRepository serverRepository, SubscriptionRepository subscriptionRepository, RoleRepository roleRepository) {
        this.name = "membros-inativos";
        this.playerRepository = playerRepository;
        this.serverRepository = serverRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    protected void execute(SlashCommandEvent slashCommandEvent) {
        slashCommandEvent.deferReply(true).queue();

        String guildId = slashCommandEvent.getGuild().getId();
        new SchemaContext().setSchema(guildId);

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

        Permissions permissions = new Permissions();

        if(valid.get() == false && !permissions.isAdm(slashCommandEvent.getMember())) {
            Components components = new Components();
            EmbedBuilder embed = components.notice("#FF0000", "Você não tem permissão para executar esse comando.");
            slashCommandEvent.getHook()
                    .editOriginalEmbeds(embed.build())
                    .queue();
            return;
        }

        Optional<ServerEntity> server = serverRepository.findServerEntityByGuildid(slashCommandEvent.getGuild().getId());

        Optional<SubscriptionEntity> subscription = subscriptionRepository.findByServer(server.get());

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime end = subscription.get().getCurrentperiodend();

        Integer pricePro = subscription.get().getPlan().getPrice();

        Locale localBrasil = new Locale("pt", "BR");
        String formatPricePro = NumberFormat.getCurrencyInstance(localBrasil).format(pricePro / 100.0);

        // Valido se o TRIAL venceu
        if(subscription.get().getStatus().equals(SubscriptionEntity.Status.TRIAL) && now.isAfter(end)) {
            Components components = new Components();
            EmbedBuilder embedBuilder = components.expiredSubscription("TRIAL", formatPricePro);

            slashCommandEvent.getHook().editOriginalEmbeds(embedBuilder.build()).queue();
            return;
        }

        // Valido se o PRO venceu ou se Status = EXPIRED
        if((subscription.get().getStatus().equals(SubscriptionEntity.Status.ACTIVE) || (subscription.get().getStatus().equals(SubscriptionEntity.Status.EXPIRED))) && now.isAfter(end)) {

            if(subscription.get().getStatus().equals(SubscriptionEntity.Status.ACTIVE)) {
                Optional<SubscriptionEntity> subscriptionPro = subscriptionRepository.findByServer(server.get());

                SubscriptionEntity subscriptionEntity = subscriptionPro.get();
                subscriptionEntity.setStatus(SubscriptionEntity.Status.EXPIRED);
                subscriptionRepository.save(subscriptionEntity);
            }

            Components components = new Components();
            EmbedBuilder embedBuilder = components.expiredSubscription("PRO", formatPricePro);

            slashCommandEvent.getHook().editOriginalEmbeds(embedBuilder.build()).queue();
            return;
        }

        // Valida se foi cancelado
        if(subscription.get().getStatus().equals(SubscriptionEntity.Status.CANCELED)) {
            Components components = new Components();
            EmbedBuilder embedBuilder = components.expiredSubscription("PRO", formatPricePro);

            slashCommandEvent.getHook().editOriginalEmbeds(embedBuilder.build()).queue();
            return;
        }

        // <- Se está pago ->
        FilterInativos filterOff = new FilterInativos(playerRepository);

        try {
            String temDir = System.getProperty("java.io.tmpdir");
            File file = new File(temDir + "metrics.txt");

            FileWriter fileWriter = new FileWriter(file);
            BufferedWriter bufferedWriter = new BufferedWriter(fileWriter);

            // Arquivo para escrever
            String metrics = gerarMetricas(
                    slashCommandEvent.getGuild().getName(),
                    now.toString(),
                    filterOff.thirtyDayOff(),
                    filterOff.fifteenDayOff(),
                    filterOff.fiveDayOff()
            );

            bufferedWriter.write(metrics);
            bufferedWriter.close();

            slashCommandEvent.getHook().sendFiles(FileUpload.fromData(file, "metrics.txt")).queue();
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
                ┃ 👥 MEMBROS OFFLINE (+90 DIAS)                                                 ┃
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
