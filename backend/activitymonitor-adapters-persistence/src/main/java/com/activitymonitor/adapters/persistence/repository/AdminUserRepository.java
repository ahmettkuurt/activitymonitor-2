package com.activitymonitor.adapters.persistence.repository;

import com.activitymonitor.adapters.persistence.entity.AdminUserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface AdminUserRepository extends JpaRepository<AdminUserEntity, UUID> {

    Optional<AdminUserEntity> findByUsername(String username);

    @Modifying
    @Query("UPDATE AdminUserEntity u SET u.lastLoginAt = :loginAt WHERE u.id = :userId")
    void updateLastLogin(@Param("userId") UUID userId, @Param("loginAt") Instant loginAt);
}
