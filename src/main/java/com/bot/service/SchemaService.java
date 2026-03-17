package com.bot.service;

import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;

@Service
public class SchemaService {

    @Autowired
    private DataSource dataSource;

    public void createSchema(String guildId) {
        String schema = "guild" + "_" + guildId;
        Flyway flyway = Flyway.configure()
                .dataSource(dataSource)
                .schemas(schema)
                .locations("filesystem:src/main/resources/migration/tenant")
                .load();
        flyway.migrate();
    }

}
