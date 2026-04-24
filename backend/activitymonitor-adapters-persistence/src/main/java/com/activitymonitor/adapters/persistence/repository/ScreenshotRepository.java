package com.activitymonitor.adapters.persistence.repository;

import com.activitymonitor.adapters.persistence.entity.ScreenshotEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ScreenshotRepository extends JpaRepository<ScreenshotEntity, UUID> {

    List<ScreenshotEntity> findByDeviceIdAndCapturedAtBetweenOrderByCapturedAtDesc(
            UUID deviceId, Instant from, Instant to, Pageable pageable);
}
