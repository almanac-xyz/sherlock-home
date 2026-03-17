package com.bot.entity;


import jakarta.persistence.*;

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
    @JoinColumn(name = "transactionid")
    private TransactionQrCodePixEntity transactionQrCodePixEntity;
}
