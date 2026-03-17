package com.bot.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "subscription")
public class SubscriptionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "serverid")
    private ServerEntity server;

    @ManyToOne
    @JoinColumn(name = "methodid")
    private MethodEntity method;

    @ManyToOne
    @JoinColumn(name = "planid")
    private PlanEntity plan;

    @Enumerated(EnumType.STRING)
    private Status status;

    @Column()
    private LocalDateTime currentperiodstart;

    @Column()
    private LocalDateTime currentperiodend;

    @CreationTimestamp
    private Instant createdat;

    public enum Status {
        TRIAL,
        ACTIVE,
        CANCELED,
        EXPIRED
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public ServerEntity getServer() {
        return server;
    }

    public void setServer(ServerEntity server) {
        this.server = server;
    }

    public MethodEntity getMethod() {
        return method;
    }

    public void setMethod(MethodEntity method) {
        this.method = method;
    }

    public PlanEntity getPlan() {
        return plan;
    }

    public void setPlan(PlanEntity plan) {
        this.plan = plan;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public LocalDateTime getCurrentperiodstart() {
        return currentperiodstart;
    }

    public void setCurrentperiodstart(LocalDateTime currentperiodstart) {
        this.currentperiodstart = currentperiodstart;
    }

    public LocalDateTime getCurrentperiodend() {
        return currentperiodend;
    }

    public void setCurrentperiodend(LocalDateTime currentperiodend) {
        this.currentperiodend = currentperiodend;
    }

    public Instant getCreatedat() {
        return createdat;
    }

    public void setCreatedat(Instant createdat) {
        this.createdat = createdat;
    }
}
