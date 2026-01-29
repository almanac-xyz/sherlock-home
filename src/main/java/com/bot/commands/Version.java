package com.bot.commands;

import com.jagrosh.jdautilities.command.Command;
import com.jagrosh.jdautilities.command.CommandEvent;

public class Version extends Command {

    public Version() {
        this.name = "version";
    }

    @Override
    protected void execute(CommandEvent event) {

        event.reply("version: " + "1.0.0");

    }
}
