-- V1__init.sql

CREATE TABLE IF NOT EXISTS server (
    id                       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    guildid                  VARCHAR(255),
    name                     VARCHAR(255),
    email                    VARCHAR(255),
    createdat                TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS player (
    id                       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    memberid                 VARCHAR(255),
    username                 VARCHAR(255),
    guildname                VARCHAR(255),
    status                   VARCHAR(25),
    lastoffline              TIMESTAMP,
    isguildmembrer           BOOLEAN,
    leftserver               TIMESTAMP,
    joinedserver             TIMESTAMP,

    serverid                 UUID,
    CONSTRAINT fk_player_server FOREIGN KEY (serverid) REFERENCES server(id)
);

CREATE TABLE IF NOT EXISTS plan (
    id                       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name                     VARCHAR(50),
    price                    INT,
    billingcycle             VARCHAR(50),
    createdat                TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS method (
    id                       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    description              VARCHAR(50),
    createdat                TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS subscription (
    id                       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    status                   VARCHAR(50),
    currentperiodstart       TIMESTAMP,
    currentperiodend         TIMESTAMP,
    createdat                TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    serverid                 UUID,
    CONSTRAINT fk_subscription_server FOREIGN KEY (serverid) REFERENCES server(id),

    planid                   UUID,
    CONSTRAINT fk_subscription_plan FOREIGN KEY (planid) REFERENCES plan(id)
);

CREATE TABLE IF NOT EXISTS transactionqrcodepix (
    id                       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    idtransaction            VARCHAR(35),
    amount                   INT,
    status                   VARCHAR(12),
    devMode                  BOOLEAN,
    brCode                   VARCHAR(250),
    brCodeBase64             VARCHAR(5000),
    platformFee              INT,
    createdAt                TIMESTAMP,
    updatedAt                TIMESTAMP,
    expiresAt                TIMESTAMP,

    isPaid                   BOOLEAN,

    serverid                 UUID,
    CONSTRAINT fk_transactionqrcodepix_server FOREIGN KEY (serverid) REFERENCES server(id)
);

CREATE TABLE IF NOT EXISTS payment (
    id                       UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    serverid                 UUID,
    CONSTRAINT fk_payment_server FOREIGN KEY (serverid) REFERENCES server(id),

    subscriptionsid         UUID,
    CONSTRAINT fk_payment_subscription FOREIGN KEY (subscriptionsid) REFERENCES subscription(id),

    methodid         UUID,
    CONSTRAINT fk_payment_method FOREIGN KEY (methodid) REFERENCES method(id),

    transactionid UUID,
    CONSTRAINT fk_payment_transactionqrcodepix FOREIGN KEY (transactionid) REFERENCES transactionqrcodepix(id),

    createdat                TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

Create TABLE IF NOT EXISTS role (
    id                       UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    roleid                   VARCHAR(35),

    serverid                 UUID,
    CONSTRAINT fk_role_server FOREIGN KEY (serverid) REFERENCES server(id),

    createdat                TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);