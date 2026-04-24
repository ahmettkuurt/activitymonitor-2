package com.activitymonitor.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Belirli bir zaman aralığı için aktivite özeti.
 */
@Value
@Builder
public class ActivitySummary {

    UUID deviceId;
    Instant from;
    Instant to;
    long totalActiveMinutes;
    long totalAfkMinutes;
    double averageApm;
    int totalKeystrokes;
    int totalMouseClicks;
    Map<String, Long> appUsageMinutes;  // Uygulama adı -> dakika
    double productivityScore;           // 0-100 arası hesaplanan skor

    /**
     * Verimlilik skorunu hesaplar.
     * Aktif süre / (aktif + AFK süre) * 100
     */
    public static double calculateProductivityScore(long activeMinutes, long afkMinutes) {
        long total = activeMinutes + afkMinutes;
        if (total == 0) return 0;
        return Math.round((double) activeMinutes / total * 100.0 * 10) / 10.0;
    }
}
