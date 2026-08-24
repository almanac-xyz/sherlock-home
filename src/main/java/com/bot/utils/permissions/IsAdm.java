package com.bot.utils.permissions;

import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Member;

public class IsAdm {
    public boolean isAdmin(Member member) {
        if(!member.hasPermission(Permission.ADMINISTRATOR)) {
            return false;
        }
        return true;
    }
}
