package com.bot.tenant;

// Class que armazena dado em threadLocal (mesma que o sistema executa uma rotina).
public class TenantContext {
    private static final ThreadLocal<String> currentTenant = new ThreadLocal<>();

    public static void setCurrentTenant(String guildId) {
        currentTenant.set("guild" + "_" + guildId);
    }

    public static String getDefaultTenant() {
        return currentTenant.get();
    }

    public static void clear() {
        currentTenant.remove();
    }
}
