package com.activitymonitor.application.service;

import com.activitymonitor.domain.model.ActivityRecord;
import com.activitymonitor.domain.model.ActivitySummary;
import com.activitymonitor.domain.port.in.ActivityQueryUseCase;
import com.activitymonitor.domain.port.out.ActivityStoragePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ActivityQueryService implements ActivityQueryUseCase {

    private final ActivityStoragePort activityStoragePort;

    @Override
    @Transactional(readOnly = true)
    public ActivitySummary getSummary(UUID deviceId, Instant from, Instant to) {
        return activityStoragePort.computeSummary(deviceId, from, to);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActivityRecord> getRecords(UUID deviceId, Instant from, Instant to, int page, int size) {
        return activityStoragePort.findByDeviceAndTimeRange(deviceId, from, to, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActivitySummary> getDashboardSummaries() {
        return activityStoragePort.computeAllSummariesLast24Hours();
    }
}
