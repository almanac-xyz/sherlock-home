package com.bot.utils;

import com.bot.tenant.TenantContext;

public class SchemaContext {

    public void setSchema(String guildId) {
        TenantContext.setCurrentTenant(guildId);
    }

    public void cleanContext() {
        TenantContext.clear();
    }
}
