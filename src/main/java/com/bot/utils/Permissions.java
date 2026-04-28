package com.bot.utils;

import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Member;

public class Permissions {

    public boolean isAdm(Member member) {
        if(!member.hasPermission(Permission.ADMINISTRATOR)) {
            return false;
        }
        return true;
    }

}
