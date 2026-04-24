package com.activitymonitor.adapters.persistence.repository;

import com.activitymonitor.adapters.persistence.entity.DeviceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface DeviceRepository extends JpaRepository<DeviceEntity, UUID> {

    @Modifying
    @Query("UPDATE DeviceEntity d SET d.lastHeartbeat = :heartbeat WHERE d.id = :deviceId")
    void updateHeartbeat(@Param("deviceId") UUID deviceId, @Param("heartbeat") Instant heartbeat);

    @Query("SELECT COUNT(d) FROM DeviceEntity d WHERE d.lastHeartbeat < :since OR d.lastHeartbeat IS NULL")
    long countOfflineDevices(@Param("since") Instant since);
}
