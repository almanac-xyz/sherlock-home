package com.bot.repository;

import com.bot.entity.TransactionQrCodePixEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TransactionQrCodePixRepository extends JpaRepository<TransactionQrCodePixEntity, UUID> {

}
