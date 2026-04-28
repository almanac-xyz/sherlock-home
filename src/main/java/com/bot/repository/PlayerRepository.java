package com.bot.repository;

import com.bot.entity.PlayerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PlayerRepository extends JpaRepository<PlayerEntity, UUID> {

    Optional<PlayerEntity> findPlayerEntityByMemberid(String memberId);

    // Filtra players offline +5 dias
    @Query("SELECT p FROM PlayerEntity p WHERE p.lastoffline >= :fifteenDayBefore AND p.lastoffline <= :fiveDayDefore AND p.isguildmembrer = true")
    Optional<List<PlayerEntity>>findMembersFiveDayOff(
            @Param("fifteenDayBefore")LocalDateTime fifteenDayBefore,
            @Param("fiveDayDefore")LocalDateTime fiveDayDefore
            );

    // Filtra players offline +15 dias
    @Query("SELECT p FROM PlayerEntity p WHERE p.lastoffline >= :thirtyDayBefore AND p.lastoffline <= :fifteenDayBefore AND p.isguildmembrer = true")
    Optional<List<PlayerEntity>>findMembersFifteenDayOff(
            @Param("thirtyDayBefore")LocalDateTime thirtyDayBefore,
            @Param("fifteenDayBefore")LocalDateTime fifteenDayBefore
            );

    // Filtra players offline +30 dias
    @Query("SELECT p FROM PlayerEntity p WHERE p.lastoffline >= :ninetyDayBefore AND p.lastoffline <= :thirtyDayBefore AND p.isguildmembrer = true")
    Optional<List<PlayerEntity>>findMembersThirtyDayOff(
            @Param("ninetyDayBefore")LocalDateTime ninety,
            @Param("thirtyDayBefore")LocalDateTime thirty
    );

    // Filtra players offline +90 dias
    @Query("SELECT p FROM PlayerEntity p WHERE p.lastoffline <= :ninetyOneDayBefore AND p.isguildmembrer = true")
    Optional<List<PlayerEntity>>findMembersNinetyDayOff(
            @Param("ninetyOneDayBefore") LocalDateTime ninetyOneDayBefore
    );

    @Query("SELECT p.memberid FROM PlayerEntity p")
    Optional<List<String>> findAllMemberId();

    @Modifying
    @Query("UPDATE PlayerEntity p SET p.isguildmembrer = false, p.leftserver = CURRENT_TIMESTAMP WHERE p.memberid IN :ids")
    void markMembersAsLeft(@Param("ids") List<String> ids);
}
