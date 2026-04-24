package com.activitymonitor.adapters.persistence.repository;

import com.activitymonitor.adapters.persistence.entity.ActivityRecordEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ActivityRecordRepository extends JpaRepository<ActivityRecordEntity, UUID> {

    List<ActivityRecordEntity> findByDeviceIdAndStartedAtBetweenOrderByStartedAtDesc(
            UUID deviceId, Instant from, Instant to, Pageable pageable);

    @Query("SELECT DISTINCT a.deviceId FROM ActivityRecordEntity a WHERE a.startedAt >= :since")
    List<UUID> findActiveDeviceIdsSince(@Param("since") Instant since);

    @Query("SELECT SUM(FUNCTION('EXTRACT', 'EPOCH', a.endedAt) - FUNCTION('EXTRACT', 'EPOCH', a.startedAt)) / 60 " +
           "FROM ActivityRecordEntity a WHERE a.deviceId = :deviceId AND a.startedAt BETWEEN :from AND :to AND a.afkDuringSession = false")
    Long sumActiveMinutes(@Param("deviceId") UUID deviceId, @Param("from") Instant from, @Param("to") Instant to);

    @Query("SELECT SUM(a.keystrokeCount) FROM ActivityRecordEntity a WHERE a.deviceId = :deviceId AND a.startedAt BETWEEN :from AND :to")
    Long sumKeystrokes(@Param("deviceId") UUID deviceId, @Param("from") Instant from, @Param("to") Instant to);

    @Query("SELECT SUM(a.mouseClickCount) FROM ActivityRecordEntity a WHERE a.deviceId = :deviceId AND a.startedAt BETWEEN :from AND :to")
    Long sumMouseClicks(@Param("deviceId") UUID deviceId, @Param("from") Instant from, @Param("to") Instant to);

    @Query("SELECT a.applicationName, SUM(FUNCTION('EXTRACT', 'EPOCH', a.endedAt) - FUNCTION('EXTRACT', 'EPOCH', a.startedAt)) / 60 " +
           "FROM ActivityRecordEntity a WHERE a.deviceId = :deviceId AND a.startedAt BETWEEN :from AND :to " +
           "GROUP BY a.applicationName ORDER BY 2 DESC")
    List<Object[]> sumAppUsageMinutes(@Param("deviceId") UUID deviceId, @Param("from") Instant from, @Param("to") Instant to);
}
