package com.bot.utils.filter;

import com.bot.entity.PlayerEntity;
import com.bot.repository.PlayerRepository;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class FilterOff {
    public final PlayerRepository playerRepository;

    public FilterOff(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    LocalDateTime now = LocalDateTime.now();

    public StringBuffer fifteenDayOff() {

        LocalDateTime thirtyOneDayBefore = now.minusDays(30);
        LocalDateTime sixteenDayBefore = now.minusDays(15);

        Optional<List<PlayerEntity>> playerEntityListFifteenDayOff = playerRepository.findMembersFifteenDayOff(thirtyOneDayBefore, sixteenDayBefore);

        StringBuffer save = new StringBuffer();

        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

        playerEntityListFifteenDayOff.get().forEach(player -> {

            Date toDate = new Date(player.getLastoffline().getDate());
            String dateformatted = formatter.format(toDate);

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
