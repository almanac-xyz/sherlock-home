package com.bot.entity;


import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payment")
public class PaymentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "serverid")
    private ServerEntity server;

    @ManyToOne
    @JoinColumn(name = "subscriptionsid")
    private SubscriptionEntity subscriptionEntity;

    @ManyToOne
    @JoinColumn(name = "methodid")
    private MethodEntity method;

    @ManyToOne
    @JoinColumn(name = "transactionid")
    private TransactionQrCodePixEntity transactionQrCodePixEntity;

    @CreationTimestamp
    private Instant createdat;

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

    public SubscriptionEntity getSubscriptionEntity() {
        return subscriptionEntity;
    }

    public void setSubscriptionEntity(SubscriptionEntity subscriptionEntity) {
        this.subscriptionEntity = subscriptionEntity;
    }

    public MethodEntity getMethod() {
        return method;
    }

    public void setMethod(MethodEntity method) {
        this.method = method;
    }

    public TransactionQrCodePixEntity getTransactionQrCodePixEntity() {
        return transactionQrCodePixEntity;
    }

    public void setTransactionQrCodePixEntity(TransactionQrCodePixEntity transactionQrCodePixEntity) {
        this.transactionQrCodePixEntity = transactionQrCodePixEntity;
    }

    public Instant getCreatedat() {
        return createdat;
    }

    public void setCreatedat(Instant createdat) {
        this.createdat = createdat;
    }
}
