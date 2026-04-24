package com.activitymonitor.adapters.web.controller;

import com.activitymonitor.adapters.web.dto.response.ActivitySummaryResponse;
import com.activitymonitor.adapters.web.dto.response.DeviceResponse;
import com.activitymonitor.domain.model.ActivitySummary;
import com.activitymonitor.domain.model.Device;
import com.activitymonitor.domain.port.in.ActivityQueryUseCase;
import com.activitymonitor.domain.port.in.DeviceQueryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Admin dashboard endpoint'leri.
 * Frontend API sözleşmesiyle uyumlu route'lar.
 *
 * Route haritası:
 * GET /api/v1/admin/dashboard/stats        - DashboardStats özeti
 * GET /api/v1/admin/dashboard/summaries    - Tüm cihaz özetleri
 * GET /api/v1/admin/devices                - Cihaz listesi
 * GET /api/v1/admin/devices/{id}           - Tekil cihaz
 * GET /api/v1/admin/devices/{id}/summary   - Cihaz aktivite özeti
 * GET /api/v1/admin/devices/{id}/activities - Sayfalanmış aktivite kayıtları
 */
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'VIEWER')")
public class AdminDashboardController {

    private final ActivityQueryUseCase activityQueryUseCase;
    private final DeviceQueryUseCase deviceQueryUseCase;

    // ============================================================
    // Dashboard endpoint'leri
    // ============================================================

    /**
     * GET /api/v1/admin/dashboard/stats
     * Frontend DashboardStats tipine uygun özet istatistikler.
     */
    @GetMapping("/dashboard/stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        List<Device> devices = deviceQueryUseCase.listAll();
        long online = devices.stream().filter(d -> d.computeStatus() == Device.DeviceStatus.ONLINE).count();
        long offline = devices.stream().filter(d -> d.computeStatus() == Device.DeviceStatus.OFFLINE).count();
        long warning = devices.stream().filter(d ->
                d.computeStatus() == Device.DeviceStatus.WARNING ||
                d.computeStatus() == Device.DeviceStatus.CRITICAL).count();

        Instant now = Instant.now();
        Instant startOfDay = now.truncatedTo(ChronoUnit.DAYS);
        List<ActivitySummary> summaries = activityQueryUseCase.getDashboardSummaries();
        long totalActiveMinutes = summaries.stream().mapToLong(ActivitySummary::getTotalActiveMinutes).sum();
        double avgProductivity = summaries.stream()
                .mapToDouble(ActivitySummary::getProductivityScore)
                .average().orElse(0.0);

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalDevices", devices.size());
        stats.put("onlineDevices", online);
        stats.put("offlineDevices", offline);
        stats.put("warningDevices", warning);
        stats.put("totalActiveMinutesToday", totalActiveMinutes);
        stats.put("averageProductivityScore", Math.round(avgProductivity * 10.0) / 10.0);
        stats.put("totalScreenshotsToday", 0); // Screenshot sayısı ayrı servisten gelir

        return ResponseEntity.ok(stats);
    }

    /**
     * GET /api/v1/admin/dashboard/summaries
     * Tüm cihazlar için son 24 saat aktivite özeti.
     */
    @GetMapping("/dashboard/summaries")
    public ResponseEntity<List<ActivitySummaryResponse>> getDashboardSummaries() {
        List<ActivitySummaryResponse> summaries = activityQueryUseCase.getDashboardSummaries()
                .stream()
                .map(ActivitySummaryResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(summaries);
    }

    // ============================================================
    // Device endpoint'leri
    // ============================================================

    /**
     * GET /api/v1/admin/devices
     */
    @GetMapping("/devices")
    public ResponseEntity<List<DeviceResponse>> listDevices() {
        List<DeviceResponse> devices = deviceQueryUseCase.listAll().stream()
                .map(DeviceResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(devices);
    }

    /**
     * GET /api/v1/admin/devices/{id}
     */
    @GetMapping("/devices/{id}")
    public ResponseEntity<DeviceResponse> getDevice(@PathVariable UUID id) {
        return deviceQueryUseCase.getById(id)
                .map(DeviceResponse::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * GET /api/v1/admin/devices/{id}/summary?from=...&to=...
     * Cihaz aktivite özeti - frontend useDeviceSummary hook'u için.
     */
    @GetMapping("/devices/{id}/summary")
    public ResponseEntity<ActivitySummaryResponse> getDeviceSummary(
            @PathVariable UUID id,
            @RequestParam Instant from,
            @RequestParam Instant to) {

        ActivitySummaryResponse summary = ActivitySummaryResponse.from(
                activityQueryUseCase.getSummary(id, from, to));
        return ResponseEntity.ok(summary);
    }

    /**
     * GET /api/v1/admin/devices/{id}/activities?from=...&to=...&page=0&size=50
     * Sayfalanmış aktivite kayıtları - frontend PaginatedResponse<ActivityRecord> için.
     */
    @GetMapping("/devices/{id}/activities")
    public ResponseEntity<Map<String, Object>> getDeviceActivities(
            @PathVariable UUID id,
            @RequestParam Instant from,
            @RequestParam Instant to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {

        var records = activityQueryUseCase.getRecords(id, from, to, page, size);

        // Frontend PaginatedResponse<ActivityRecord> formatına uygun
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("content", records);
        response.put("page", page);
        response.put("size", size);
        response.put("totalElements", records.size()); // Gerçek implementasyonda total count gelir
        response.put("totalPages", 1);

        return ResponseEntity.ok(response);
    }

    // ============================================================
    // Legacy endpoint'ler (geriye dönük uyumluluk)
    // ============================================================

    @GetMapping("/activity/summary")
    public ResponseEntity<ActivitySummaryResponse> getActivitySummaryLegacy(
            @RequestParam UUID deviceId,
            @RequestParam Instant from,
            @RequestParam Instant to) {
        return getDeviceSummary(deviceId, from, to);
    }

    @GetMapping("/activity/dashboard")
    public ResponseEntity<List<ActivitySummaryResponse>> getDashboardLegacy() {
        return getDashboardSummaries();
    }
}
