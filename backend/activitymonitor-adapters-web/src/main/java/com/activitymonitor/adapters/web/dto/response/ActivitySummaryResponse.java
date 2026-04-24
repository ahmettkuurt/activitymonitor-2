package com.activitymonitor.adapters.web.dto.response;

import com.activitymonitor.domain.model.ActivitySummary;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Aktivite özeti yanıt DTO'su.
 * Frontend ActivitySummary tipine tam uyumlu:
 * - deviceId: string (UUID)
 * - topApps: AppUsageEntry[] (appUsageMinutes'tan türetilir)
 */
@Value
@Builder
public class ActivitySummaryResponse {

    String deviceId;
    Instant from;
    Instant to;
    long totalActiveMinutes;
    long totalAfkMinutes;
    int totalKeystrokes;
    int totalMouseClicks;
    double productivityScore;
    double averageApm;
    Map<String, Long> appUsageMinutes;

    /**
     * Frontend topApps: AppUsageEntry[] - appUsageMinutes'tan türetilen sıralı liste.
     */
    List<AppUsageEntry> topApps;

    @Value
    @Builder
    public static class AppUsageEntry {
        String applicationName;
        long totalMinutes;
        double percentage;
    }

    public static ActivitySummaryResponse from(ActivitySummary summary) {
        Map<String, Long> appUsage = summary.getAppUsageMinutes() != null
                ? summary.getAppUsageMinutes()
                : Collections.emptyMap();

        long totalMinutes = appUsage.values().stream().mapToLong(Long::longValue).sum();

        List<AppUsageEntry> topApps = appUsage.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .map(e -> AppUsageEntry.builder()
                        .applicationName(e.getKey())
                        .totalMinutes(e.getValue())
                        .percentage(totalMinutes > 0 ? Math.round(e.getValue() * 1000.0 / totalMinutes) / 10.0 : 0.0)
                        .build())
                .collect(Collectors.toList());

        return ActivitySummaryResponse.builder()
                .deviceId(summary.getDeviceId() != null ? summary.getDeviceId().toString() : null)
                .from(summary.getFrom())
                .to(summary.getTo())
                .totalActiveMinutes(summary.getTotalActiveMinutes())
                .totalAfkMinutes(summary.getTotalAfkMinutes())
                .totalKeystrokes(summary.getTotalKeystrokes())
                .totalMouseClicks(summary.getTotalMouseClicks())
                .productivityScore(summary.getProductivityScore())
                .averageApm(summary.getAverageApm())
                .appUsageMinutes(appUsage)
                .topApps(topApps)
                .build();
    }
}
