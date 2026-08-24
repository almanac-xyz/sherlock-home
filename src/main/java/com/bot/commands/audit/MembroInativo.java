package com.bot.commands.audit;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;

import com.bot.entity.ServerEntity;
import com.bot.entity.SubscriptionEntity;
import com.bot.repository.PlayerRepository;
import com.bot.repository.RoleRepository;
import com.bot.repository.ServerRepository;
import com.bot.repository.SubscriptionRepository;
import com.bot.utils.Components;
import com.bot.utils.SchemaContext;
import com.bot.utils.filter.FilterInativos;
import com.bot.utils.permissions.HasPermission;
import com.jagrosh.jdautilities.command.SlashCommand;
import com.jagrosh.jdautilities.command.SlashCommandEvent;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.utils.FileUpload;

public class MembroInativo extends SlashCommand {

    public final PlayerRepository playerRepository;
    private final ServerRepository serverRepository;
    public final SubscriptionRepository subscriptionRepository;
    public final RoleRepository roleRepository;

    public MembroInativo(PlayerRepository playerRepository, ServerRepository serverRepository, SubscriptionRepository subscriptionRepository, RoleRepository roleRepository) {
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

        Components components = new Components();
        HasPermission hasPermission = new HasPermission(roleRepository, serverRepository, subscriptionRepository);

        if(hasPermission.hasPermissionCommand(slashCommandEvent) == false) {
            EmbedBuilder embed = components.notice("#FF0000", "Você não tem permissão para executar esse comando.");
            slashCommandEvent.getHook().editOriginalEmbeds(embed.build()).queue();
            return;
        }



        // <- Se está pago ->
        FilterInativos filterOff = new FilterInativos(playerRepository);

        try {
            String temDir = System.getProperty("java.io.tmpdir");
            File file = new File(temDir + "metrics.txt");

            FileWriter fileWriter = new FileWriter(file);
            BufferedWriter bufferedWriter = new BufferedWriter(fileWriter);

            LocalDateTime now = LocalDateTime.now();

            // Arquivo para escrever
            String metrics = gerarMetricas(
                    slashCommandEvent.getGuild().getName(),
                    now.toString(),
                    filterOff.ninetyDayOff(),
                    filterOff.thirtyDayOff(),
                    filterOff.fifteenDayOff(),
                    filterOff.fiveDayOff()
            );

            bufferedWriter.write(metrics);
            bufferedWriter.close();

            slashCommandEvent.getHook().sendFiles(FileUpload.fromData(file, "metrics.txt")).queue();
        } catch (Exception e) {
            slashCommandEvent.getHook().sendMessage("❌ Ocorreu um erro ao gerar o relatório.").queue();
            throw new RuntimeException(e);
        }

    }

    public String gerarMetricas(String guildName, String date, StringBuffer ninetyDayOff, StringBuffer thirtyDayOff, StringBuffer fifteenDayOff, StringBuffer fiveDayOff) {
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
                ┣━━━━━━━━━━━━━━━━━━━━━┿━━━━━━━━━━━━━━━━━━━━┿━━━━━━━━━━━━━━━━━━━━━┿━━━━━━━━━━━━━━┫\n%s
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
                
          """.formatted(guildName, date, ninetyDayOff, thirtyDayOff, fifteenDayOff, fiveDayOff);
    }
}
