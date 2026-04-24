package com.activitymonitor.adapters.web.controller;

import com.activitymonitor.adapters.web.dto.response.ScreenshotDownloadResponse;
import com.activitymonitor.adapters.web.dto.response.ScreenshotResponse;
import com.activitymonitor.domain.port.in.ScreenshotQueryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Admin ekran görüntüsü yönetim endpoint'leri.
 *
 * Route haritası (frontend API sözleşmesiyle uyumlu):
 * GET /api/v1/admin/devices/{deviceId}/screenshots  - Cihaza ait ekran görüntüleri
 * GET /api/v1/admin/screenshots/{id}/download       - Presigned URL
 */
@RestController
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
public class AdminScreenshotController {

    private final ScreenshotQueryUseCase screenshotQueryUseCase;

    /**
     * GET /api/v1/admin/devices/{deviceId}/screenshots?from=...&to=...&page=0&size=20
     * Frontend PaginatedResponse<Screenshot> formatında döner.
     */
    @GetMapping("/api/v1/admin/devices/{deviceId}/screenshots")
    public ResponseEntity<Map<String, Object>> listScreenshotsByDevice(
            @PathVariable UUID deviceId,
            @RequestParam Instant from,
            @RequestParam Instant to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        List<ScreenshotResponse> screenshots = screenshotQueryUseCase
                .listByDevice(deviceId, from, to, page, size)
                .stream()
                .map(ScreenshotResponse::from)
                .collect(Collectors.toList());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("content", screenshots);
        response.put("page", page);
        response.put("size", size);
        response.put("totalElements", screenshots.size());
        response.put("totalPages", 1);

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/v1/admin/screenshots/{id}/download
     * Presigned URL + nonce + authTag döner.
     *
     * GÜVENLİK: Şifreli veri sunucu tarafında hiçbir zaman deşifre edilmez.
     * Tarayıcı WebCrypto API ile deşifre eder.
     */
    @GetMapping("/api/v1/admin/screenshots/{id}/download")
    public ResponseEntity<ScreenshotDownloadResponse> getDownloadInfo(@PathVariable UUID id) {
        return ResponseEntity.ok(
                ScreenshotDownloadResponse.from(
                        screenshotQueryUseCase.getDownloadInfo(id)));
    }

    /**
     * GET /api/v1/admin/screenshots (legacy - geriye dönük uyumluluk)
     */
    @GetMapping("/api/v1/admin/screenshots")
    public ResponseEntity<List<ScreenshotResponse>> listScreenshotsLegacy(
            @RequestParam UUID deviceId,
            @RequestParam Instant from,
            @RequestParam Instant to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        List<ScreenshotResponse> screenshots = screenshotQueryUseCase
                .listByDevice(deviceId, from, to, page, size)
                .stream()
                .map(ScreenshotResponse::from)
                .collect(Collectors.toList());

        return ResponseEntity.ok(screenshots);
    }
}
