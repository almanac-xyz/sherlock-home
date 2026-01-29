package com.bot.event;

import net.dv8tion.jda.api.events.GenericEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.EventListener;

public class Listener implements EventListener {

    @Override
    public void onEvent(GenericEvent event) {
        System.out.println("Listening events");
        if(event instanceof MessageReceivedEvent) onMessage((MessageReceivedEvent) event);

    }

    private void onMessage(MessageReceivedEvent event) {

        if(event.getAuthor().isBot()) {
            return;
        }

        String message = event.getMessage().getContentDisplay();

        System.out.println(message);

    }
}
