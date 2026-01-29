package com.bot.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.UUID;

@Entity
@Table(name = "player")
@Data
public class PlayerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID playerid;

    private String memberid;

    private String username;

    private String guildname;

    private Status status;

    @Column(nullable = true)
    private Date lastoffline;

    private Boolean isguildmembrer;

    @Column(nullable = true)
    private Date lastcheckedguildmembrer;

    @ManyToOne
    @JoinColumn(name = "serverid")
    private ServerEntity server;

    public void setLas() {
    }

    public enum Status {
        OFF,
        ON
    }

    public UUID getPlayerid() {
        return playerid;
    }

    public void setPlayerid(UUID playerid) {
        this.playerid = playerid;
    }

    public String getMemberid() {
        return memberid;
    }

    public void setMemberid(String memberid) {
        this.memberid = memberid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getGuildname() {
        return guildname;
    }

    public void setGuildname(String guildname) {
        this.guildname = guildname;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Date getLastoffline() {
        return lastoffline;
    }

    public void setLastoffline(Date lastoffline) {
        this.lastoffline = lastoffline;
    }

    public Boolean getIsguildmembrer() {
        return isguildmembrer;
    }

    public void setIsguildmembrer(Boolean isguildmembrer) {
        this.isguildmembrer = isguildmembrer;
    }

    public Date getLastcheckedguildmembrer() {
        return lastcheckedguildmembrer;
    }

    public void setLastcheckedguildmembrer(Date lastcheckedguildmembrer) {
        this.lastcheckedguildmembrer = lastcheckedguildmembrer;
    }

    public ServerEntity getServer() {
        return server;
    }

    public void setServer(ServerEntity server) {
        this.server = server;
    }
}
