package com.bot.repository;

import com.bot.entity.ServerEntity;
import com.bot.entity.TransactionQrCodePixEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TransactionQrCodePixRepository extends JpaRepository<TransactionQrCodePixEntity, UUID> {

    // Filtra por transactions validas que ainda não foram pagas
    @Query("SELECT t FROM TransactionQrCodePixEntity t WHERE t.expiresAt >= :now AND t.isPaid = false AND t.server = :server ORDER BY t.expiresAt DESC LIMIT 1")
    Optional<TransactionQrCodePixEntity>findTransactionQrCodePixValid(
            @Param("now") OffsetDateTime now,
            @Param("server") ServerEntity server
    );

}
