package com.activitymonitor.adapters.web.controller;

import com.activitymonitor.adapters.web.dto.request.ActivityBatchRequest;
import com.activitymonitor.adapters.web.dto.request.LifecycleEventRequest;
import com.activitymonitor.domain.port.in.ActivityIngestionUseCase;
import com.activitymonitor.domain.port.in.LifecycleUseCase;
import com.activitymonitor.domain.port.in.ScreenshotIngestionUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Base64;
import java.util.UUID;

/**
 * Ajan'dan gelen veri alım endpoint'leri.
 * mTLS ile kimlik doğrulama zorunludur.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityIngestionUseCase activityIngestionUseCase;
    private final ScreenshotIngestionUseCase screenshotIngestionUseCase;
    private final LifecycleUseCase lifecycleUseCase;

    /**
     * POST /api/v1/activity
     * Ajan'dan gelen aktivite batch'ini alır.
     */
    @PostMapping("/activity")
    public ResponseEntity<Void> ingestActivity(
            @Valid @RequestBody ActivityBatchRequest request,
            @AuthenticationPrincipal UserDetails device) {

        UUID deviceId = UUID.fromString(device.getUsername());
        activityIngestionUseCase.handle(request.toDomain(deviceId));
        return ResponseEntity.accepted().build(); // 202
    }

    /**
     * POST /api/v1/screenshots
     * Ajan'dan gelen şifreli ekran görüntüsünü alır.
     * Binary payload + nonce/authTag header'larla gönderilir.
     */
    @PostMapping(value = "/screenshots", consumes = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public ResponseEntity<Void> ingestScreenshot(
            @RequestBody byte[] encryptedImage,
            @RequestHeader("X-Nonce") String nonceBase64,
            @RequestHeader("X-Auth-Tag") String authTagBase64,
            @AuthenticationPrincipal UserDetails device) {

        UUID deviceId = UUID.fromString(device.getUsername());
        byte[] nonce = Base64.getDecoder().decode(nonceBase64);
        byte[] authTag = Base64.getDecoder().decode(authTagBase64);

        screenshotIngestionUseCase.handle(encryptedImage, nonce, authTag, deviceId);
        return ResponseEntity.accepted().build(); // 202
    }

    /**
     * POST /api/v1/lifecycle
     * Ajan başlatma/durdurma/hata olaylarını alır.
     */
    @PostMapping("/lifecycle")
    public ResponseEntity<Void> lifecycle(
            @Valid @RequestBody LifecycleEventRequest request,
            @AuthenticationPrincipal UserDetails device) {

        lifecycleUseCase.handle(request.toDomain());
        return ResponseEntity.noContent().build(); // 204
    }
}
