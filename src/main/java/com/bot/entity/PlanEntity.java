package com.bot.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "plan")
public class PlanEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    private String name;

    private Integer price;

    @Enumerated(EnumType.STRING)
    private BillingCycle billingcycle;

    @CreationTimestamp
    private Instant createdat;

    public enum BillingCycle {
        MONTHLY
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getPrice() {
        return price;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    public BillingCycle getBillingcycle() {
        return billingcycle;
    }

    public void setBillingcycle(BillingCycle billingcycle) {
        this.billingcycle = billingcycle;
    }

    public Instant getCreatedat() {
        return createdat;
    }

    public void setCreatedat(Instant createdat) {
        this.createdat = createdat;
    }
}

