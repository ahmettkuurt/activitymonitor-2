package com.activitymonitor.domain.port.out;

import com.activitymonitor.domain.model.Screenshot;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Ekran görüntüsü depolama outbound portu.
 */
public interface ScreenshotStoragePort {

    /**
     * Şifreli görüntüyü nesne deposuna (S3/MinIO) yükler ve metadata'yı döner.
     */
    Screenshot uploadAndSave(byte[] encryptedData, byte[] nonce, byte[] authTag, UUID deviceId);

    List<Screenshot> findByDeviceAndTimeRange(UUID deviceId, Instant from, Instant to, int page, int size);

    Optional<Screenshot> findById(UUID id);

    /**
     * Presigned download URL üretir (geçici erişim).
     */
    String generatePresignedUrl(String storagePath, int expiryMinutes);
}
