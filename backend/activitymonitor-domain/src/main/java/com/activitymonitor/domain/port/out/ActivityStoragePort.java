package com.activitymonitor.domain.port.out;

import com.activitymonitor.domain.model.ActivityBatch;
import com.activitymonitor.domain.model.ActivityRecord;
import com.activitymonitor.domain.model.ActivitySummary;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Aktivite verisi depolama outbound portu.
 */
public interface ActivityStoragePort {

    void saveBatch(ActivityBatch batch);

    List<ActivityRecord> findByDeviceAndTimeRange(UUID deviceId, Instant from, Instant to, int page, int size);

    ActivitySummary computeSummary(UUID deviceId, Instant from, Instant to);

    List<ActivitySummary> computeAllSummariesLast24Hours();
}
