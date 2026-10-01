package com.bot.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;

@Entity
@Table(name = "player")
public class PlayerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    private String memberid;

    private String username;

    private String guildname;

    private String status;

    @Column(nullable = true)
    private Date lastoffline;

    private Boolean isguildmembrer;

    @Column(nullable = true)
    private Date joinedserver;

    @Column(nullable = true)
    private Date leftserver;

    @ManyToOne
    @JoinColumn(name = "serverid")
    private ServerEntity server;

    public enum Status {
        OFF,
        ON
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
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

    public Date getJoinedserver() {
        return joinedserver;
    }

    public void setJoinedserver(Date joinedserver) {
        this.joinedserver = joinedserver;
    }

    public Date getLeftserver() {
        return leftserver;
    }

    public void setLeftserver(Date leftserver) {
        this.leftserver = leftserver;
    }

    public ServerEntity getServer() {
        return server;
    }

    public void setServer(ServerEntity server) {
        this.server = server;
    }
}
