package com.activitymonitor.adapters.persistence.adapter;

import com.activitymonitor.adapters.persistence.entity.ActivityRecordEntity;
import com.activitymonitor.adapters.persistence.repository.ActivityRecordRepository;
import com.activitymonitor.domain.model.ActivityBatch;
import com.activitymonitor.domain.model.ActivityRecord;
import com.activitymonitor.domain.model.ActivitySummary;
import com.activitymonitor.domain.port.out.ActivityStoragePort;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaActivityAdapter implements ActivityStoragePort {

    private final ActivityRecordRepository activityRecordRepository;

    @Override
    public void saveBatch(ActivityBatch batch) {
        List<ActivityRecordEntity> entities = batch.getRecords().stream()
                .map(r -> ActivityRecordEntity.builder()
                        .id(r.getId())
                        .deviceId(r.getDeviceId())
                        .applicationName(r.getApplicationName())
                        .windowTitle(r.getWindowTitle())
                        .startedAt(r.getStartedAt())
                        .endedAt(r.getEndedAt())
                        .keystrokeCount(r.getKeystrokeCount())
                        .mouseClickCount(r.getMouseClickCount())
                        .mouseScrollCount(r.getMouseScrollCount())
                        .afkDuringSession(r.isAfkDuringSession())
                        .build())
                .collect(Collectors.toList());
        activityRecordRepository.saveAll(entities);
    }

    @Override
    public List<ActivityRecord> findByDeviceAndTimeRange(UUID deviceId, Instant from, Instant to, int page, int size) {
        return activityRecordRepository
                .findByDeviceIdAndStartedAtBetweenOrderByStartedAtDesc(
                        deviceId, from, to, PageRequest.of(page, size))
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public ActivitySummary computeSummary(UUID deviceId, Instant from, Instant to) {
        Long activeMinutes = activityRecordRepository.sumActiveMinutes(deviceId, from, to);
        Long keystrokes = activityRecordRepository.sumKeystrokes(deviceId, from, to);
        Long mouseClicks = activityRecordRepository.sumMouseClicks(deviceId, from, to);
        List<Object[]> appUsageRaw = activityRecordRepository.sumAppUsageMinutes(deviceId, from, to);

        Map<String, Long> appUsage = new LinkedHashMap<>();
        for (Object[] row : appUsageRaw) {
            appUsage.put((String) row[0], ((Number) row[1]).longValue());
        }

        long active = activeMinutes != null ? activeMinutes : 0;
        long totalMinutes = ChronoUnit.MINUTES.between(from, to);
        long afkMinutes = Math.max(0, totalMinutes - active);

        return ActivitySummary.builder()
                .deviceId(deviceId)
                .from(from)
                .to(to)
                .totalActiveMinutes(active)
                .totalAfkMinutes(afkMinutes)
                .totalKeystrokes(keystrokes != null ? keystrokes.intValue() : 0)
                .totalMouseClicks(mouseClicks != null ? mouseClicks.intValue() : 0)
                .appUsageMinutes(appUsage)
                .productivityScore(ActivitySummary.calculateProductivityScore(active, afkMinutes))
                .averageApm(active > 0 && keystrokes != null ?
                        (double) (keystrokes + (mouseClicks != null ? mouseClicks : 0)) / active : 0)
                .build();
    }

    @Override
    public List<ActivitySummary> computeAllSummariesLast24Hours() {
        Instant now = Instant.now();
        Instant since = now.minus(24, ChronoUnit.HOURS);
        List<UUID> deviceIds = activityRecordRepository.findActiveDeviceIdsSince(since);
        return deviceIds.stream()
                .map(deviceId -> computeSummary(deviceId, since, now))
                .collect(Collectors.toList());
    }

    private ActivityRecord toDomain(ActivityRecordEntity entity) {
        return ActivityRecord.builder()
                .id(entity.getId())
                .deviceId(entity.getDeviceId())
                .applicationName(entity.getApplicationName())
                .windowTitle(entity.getWindowTitle())
                .startedAt(entity.getStartedAt())
                .endedAt(entity.getEndedAt())
                .keystrokeCount(entity.getKeystrokeCount())
                .mouseClickCount(entity.getMouseClickCount())
                .mouseScrollCount(entity.getMouseScrollCount())
                .afkDuringSession(entity.isAfkDuringSession())
                .build();
    }
}
