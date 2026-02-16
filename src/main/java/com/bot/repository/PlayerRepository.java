package com.bot.repository;

import com.bot.entity.PlayerEntity;
import com.bot.entity.ServerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlayerRepository extends JpaRepository<PlayerEntity, UUID> {

    Optional<PlayerEntity> findPlayerEntityByMemberid(String playerid);

    // Filtra players offline +5 dias

    // Filtra players offline +15 dias
    @Query("SELECT p FROM PlayerEntity p WHERE p.lastoffline >= :thirtyOneDayBefore AND p.lastoffline <= :sixteenDayBefore AND p.isguildmembrer = true")
    Optional<List<PlayerEntity>>findMembersFifteenDayOff(
            @Param("thirtyOneDayBefore")LocalDateTime thirtyOneDayBefore,
            @Param("sixteenDayBefore")LocalDateTime sixteenDayBefore
            );

    // Filtra players offline +30 dias

    // Filtra players offline +90 dias
    @Query("SELECT p FROM PlayerEntity p WHERE p.lastoffline <= :ninetyOneDayBefore AND p.isguildmembrer = true")
    Optional<List<PlayerEntity>>findMembersNinetyDayOff(
            @Param("ninetyOneDayBefore") LocalDateTime ninetyOneDayBefore
    );

}
