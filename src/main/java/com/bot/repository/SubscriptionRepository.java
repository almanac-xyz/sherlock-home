package com.bot.repository;

import com.bot.entity.ServerEntity;
import com.bot.entity.SubscriptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface SubscriptionRepository extends JpaRepository<SubscriptionEntity, UUID> {

    Optional<SubscriptionEntity> findByServer(ServerEntity server);

    @Query("SELECT s FROM SubscriptionEntity s WHERE s.server.guildid = :guildid")
    Optional<SubscriptionEntity>findSubscriptionEntitiesByGuildId(
            @Param("guildid") String guildid
    );

}
