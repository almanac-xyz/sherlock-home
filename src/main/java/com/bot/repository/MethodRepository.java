package com.bot.repository;

import com.bot.entity.MethodEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface MethodRepository extends JpaRepository<MethodEntity, UUID> {

    Optional<MethodEntity> findMethodEntityByDescription(MethodEntity.Method method);

}
