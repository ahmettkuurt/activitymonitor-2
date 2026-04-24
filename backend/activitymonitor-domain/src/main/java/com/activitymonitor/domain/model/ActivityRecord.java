package com.activitymonitor.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

/**
 * Bir kullanıcının belirli bir uygulamada geçirdiği süreyi temsil eden aktivite kaydı.
 */
@Value
@Builder
public class ActivityRecord {

    UUID id;
    UUID deviceId;
    String applicationName;
    String windowTitle;
    Instant startedAt;
    Instant endedAt;
    int keystrokeCount;
    int mouseClickCount;
    int mouseScrollCount;
    boolean afkDuringSession;

    /**
     * Oturum süresini dakika cinsinden hesaplar.
     */
    public long getDurationMinutes() {
        if (startedAt == null || endedAt == null) return 0;
        return java.time.Duration.between(startedAt, endedAt).toMinutes();
    }

    /**
     * APM (Actions Per Minute) hesaplar.
     */
    public double getActionsPerMinute() {
        long durationMinutes = getDurationMinutes();
        if (durationMinutes == 0) return 0;
        return (double) (keystrokeCount + mouseClickCount) / durationMinutes;
    }
}
