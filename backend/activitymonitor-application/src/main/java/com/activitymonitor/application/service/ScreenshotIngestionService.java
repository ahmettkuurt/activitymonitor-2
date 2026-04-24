package com.activitymonitor.application.service;

import com.activitymonitor.domain.model.Screenshot;
import com.activitymonitor.domain.port.in.ScreenshotIngestionUseCase;
import com.activitymonitor.domain.port.out.DevicePort;
import com.activitymonitor.domain.port.out.ScreenshotStoragePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Ekran görüntüsü alımı use case implementasyonu.
 *
 * BUG FIX: Önceki versiyonda yalnızca S3 upload yapılıyor, PostgreSQL'e metadata
 * kaydedilmiyordu. Bu servis her ikisini de eksiksiz gerçekleştirir.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScreenshotIngestionService implements ScreenshotIngestionUseCase {

    private final ScreenshotStoragePort screenshotStoragePort;
    private final DevicePort devicePort;

    @Override
    @Transactional
    public void handle(byte[] encryptedImage, byte[] nonce, byte[] authTag, UUID deviceId) {
        log.debug("Şifreli ekran görüntüsü alındı: deviceId={}, boyut={} bytes",
                deviceId, encryptedImage.length);

        // S3'e yükle VE PostgreSQL'e metadata kaydet (bug fix)
        Screenshot saved = screenshotStoragePort.uploadAndSave(
                encryptedImage, nonce, authTag, deviceId);

        // Cihaz heartbeat güncelle
        devicePort.updateHeartbeat(deviceId, Instant.now());

        log.info("Ekran görüntüsü kaydedildi: id={}, deviceId={}, path={}",
                saved.getId(), deviceId, saved.getStoragePath());
    }
}
