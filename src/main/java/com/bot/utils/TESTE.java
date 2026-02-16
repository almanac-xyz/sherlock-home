package com.bot.utils;

import com.bot.entity.PlayerEntity;
import com.bot.repository.PlayerRepository;
import com.bot.utils.filter.FilterOff;
import com.jagrosh.jdautilities.command.Command;
import com.jagrosh.jdautilities.command.CommandEvent;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class TESTE extends Command {

    public final PlayerRepository playerRepository;

    public TESTE(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
        this.name = "report-txt";
    }

    @Override
    protected void execute(CommandEvent event) {

        LocalDateTime now = LocalDateTime.now();

        LocalDateTime ninetyOneDayBefore = now.minusDays(90);

//        Optional<List<PlayerEntity>> playerEntityListNinety = playerRepository.findMembersNinetyDayOff(ninetyOneDayBefore);


        StringBuffer playerEntityListFifteenDayOff = new FilterOff(playerRepository).fifteenDayOff();

//        playerEntityListNinety.get().forEach(memberNinetyDayOff -> {
//            System.out.println("chegou aqui");
//            System.out.println("90: " + memberNinetyDayOff.getUsername());
//
//        });

    }
}
