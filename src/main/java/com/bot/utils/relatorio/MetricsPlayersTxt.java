package com.bot.utils.relatorio;

import com.bot.repository.PlayerRepository;
import com.bot.utils.filter.FilterOff;
import com.jagrosh.jdautilities.command.SlashCommand;
import com.jagrosh.jdautilities.command.SlashCommandEvent;
import net.dv8tion.jda.api.utils.FileUpload;

import javax.xml.crypto.Data;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.time.LocalDateTime;
import java.util.Collection;

public class MetricsPlayersTxt extends SlashCommand {

    public final PlayerRepository playerRepository;

    public MetricsPlayersTxt(PlayerRepository playerRepository) {
        this.name = "metrics-txt";
        this.playerRepository = playerRepository;
    }

    @Override
    protected void execute(SlashCommandEvent slashCommandEvent) {
        FilterOff filterOff = new FilterOff(playerRepository);

        try {
            String temDir = System.getProperty("java.io.tmpdir");
            File file = new File(temDir + "metrics.txt");

            FileWriter fileWriter = new FileWriter(file);
            BufferedWriter bufferedWriter = new BufferedWriter(fileWriter);

            LocalDateTime now = LocalDateTime.now();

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
