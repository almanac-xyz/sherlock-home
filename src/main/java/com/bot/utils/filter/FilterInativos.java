package com.bot.utils.filter;

import com.bot.entity.PlayerEntity;
import com.bot.repository.PlayerRepository;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class FilterInativos {
    public final PlayerRepository playerRepository;

    public FilterInativos(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    LocalDateTime now = LocalDateTime.now();
    SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

    public StringBuffer ninetyDayOff() {
        LocalDateTime ninety = now.minusDays(90);

        Optional<List<PlayerEntity>> playerEntityListNinetyDayOff = playerRepository.findMembersNinetyDayOff(ninety);

        StringBuffer save = new StringBuffer();

        playerEntityListNinetyDayOff.get().forEach(player -> {

            String dateformatted = formatter.format(player.getLastoffline());

            save.append(
                    "      ┃ %s │ %s │ %s │ 🔴 %s ┃\n".formatted(
                            col(player.getUsername(), 19),
                            col(player.getGuildname(), 18),
                            col(dateformatted, 19),
                            col(player.getStatus().toString(), 9)
                    ));
        });

        return save;
    }

    public StringBuffer fifteenDayOff() {
        LocalDateTime thirty = now.minusDays(30);
        LocalDateTime sixteen = now.minusDays(15);

        Optional<List<PlayerEntity>> playerEntityListFifteenDayOff = playerRepository.findMembersFifteenDayOff(thirty, sixteen);

        StringBuffer save = new StringBuffer();

        playerEntityListFifteenDayOff.get().forEach(player -> {

            String dateformatted = formatter.format(player.getLastoffline());

            save.append(
                    "      ┃ %s │ %s │ %s │ 🔴 %s ┃\n".formatted(
                       col(player.getUsername(), 19),
                       col(player.getGuildname(), 18),
                       col(dateformatted, 19),
                       col(player.getStatus().toString(), 9)
               ));
            });

        return save;
    }

    public StringBuffer thirtyDayOff() {
        LocalDateTime ninety = now.minusDays(90);
        LocalDateTime thirty = now.minusDays(30);

        Optional<List<PlayerEntity>> playerEntityListThirtyDayOff = playerRepository.findMembersThirtyDayOff(ninety, thirty);

        StringBuffer save = new StringBuffer();

        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

        playerEntityListThirtyDayOff.get().forEach(player -> {

            String dateformatted = formatter.format(player.getLastoffline());

            save.append(
                    "      ┃ %s │ %s │ %s │ 🔴 %s ┃\n".formatted(
                            col(player.getUsername(), 19),
                            col(player.getGuildname(), 18),
                            col(dateformatted, 19),
                            col(player.getStatus().toString(), 9)
                    ));
        });

        return save;
    }

    public StringBuffer fiveDayOff() {
        LocalDateTime fifteenDayBefore = now.minusDays(15);
        LocalDateTime fiveDayDefore = now.minusDays(5);

        Optional<List<PlayerEntity>> playerEntityListFiveDayOff = playerRepository.findMembersFiveDayOff(fifteenDayBefore, fiveDayDefore);

        StringBuffer save = new StringBuffer();

        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

        playerEntityListFiveDayOff.get().forEach(player -> {

            String dateformatted = formatter.format(player.getLastoffline());

            save.append(
                    "      ┃ %s │ %s │ %s │ 🔴 %s ┃\n".formatted(
                            col(player.getUsername(), 19),
                            col(player.getGuildname(), 18),
                            col(dateformatted, 19),
                            col(player.getStatus().toString(), 9)
                    ));
        });

        return save;
    }

    public static String col(String text, int size) {
        if(text == null) {
            text = "—";
        }

        if(text.length() > size) {
            text = text.substring(0, size - 3) + "...";
        }

        return String.format("%-" + size + "s", text);
    }
}
