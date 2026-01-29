package com.bot.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.UUID;

@Entity
@Table(name = "server")
@Data
public class ServerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID serverid;

    private String guildid;

    private String name;

    public UUID getServerid() {
        return serverid;
    }

    public void setServerid(UUID serverid) {
        this.serverid = serverid;
    }

    public String getGuildid() {
        return guildid;
    }

    public void setGuildid(String guildid) {
        this.guildid = guildid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}

