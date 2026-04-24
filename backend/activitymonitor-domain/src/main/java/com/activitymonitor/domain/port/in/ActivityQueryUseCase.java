package com.activitymonitor.domain.port.in;

import com.activitymonitor.domain.model.ActivityRecord;
import com.activitymonitor.domain.model.ActivitySummary;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Aktivite verisi sorgulama use case portu (Admin panel için).
 */
public interface ActivityQueryUseCase {

    /**
     * Belirli bir cihaz ve zaman aralığı için aktivite özeti döner.
     */
    ActivitySummary getSummary(UUID deviceId, Instant from, Instant to);

    /**
     * Sayfalanmış aktivite kayıtları döner.
     */
    List<ActivityRecord> getRecords(UUID deviceId, Instant from, Instant to, int page, int size);

    /**
     * Tüm cihazlar için son 24 saat özeti döner (dashboard için).
     */
    List<ActivitySummary> getDashboardSummaries();
}
