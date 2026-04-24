package com.activitymonitor.adapters.web.dto.response;

import com.activitymonitor.domain.model.Screenshot;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

/**
 * Ekran görüntüsü indirme bilgisi DTO.
 *
 * Frontend ScreenshotDownload tipine uygun:
 * {
 *   screenshotId: string,
 *   presignedUrl: string,
 *   expiresAt: string,
 *   nonceBase64: string,
 *   authTagBase64: string
 * }
 */
@Value
@Builder
public class ScreenshotDownloadResponse {

    UUID screenshotId;
    String presignedUrl;
    Instant expiresAt;
    String nonceBase64;
    String authTagBase64;

    public static ScreenshotDownloadResponse from(Screenshot.DecryptionInfo info) {
        return ScreenshotDownloadResponse.builder()
                .screenshotId(info.screenshotId())
                .presignedUrl(info.downloadUrl())
                .expiresAt(Instant.now().plusSeconds(900)) // 15 dakika
                .nonceBase64(Base64.getEncoder().encodeToString(info.nonce()))
                .authTagBase64(Base64.getEncoder().encodeToString(info.authTag()))
                .build();
    }
}
