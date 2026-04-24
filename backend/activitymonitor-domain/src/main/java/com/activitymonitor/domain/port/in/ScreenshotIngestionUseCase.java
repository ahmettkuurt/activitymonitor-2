package com.activitymonitor.domain.port.in;

import java.util.UUID;

/**
 * Ajan'dan gelen şifreli ekran görüntüsünü alan use case portu.
 */
public interface ScreenshotIngestionUseCase {

    /**
     * Şifreli ekran görüntüsünü S3'e yükler ve metadata'yı PostgreSQL'e kaydeder.
     *
     * @param encryptedImage Şifreli görüntü verisi (AES-256-GCM)
     * @param nonce          96-bit AES-GCM nonce
     * @param authTag        128-bit authentication tag
     * @param deviceId       Gönderen cihaz ID'si
     */
    void handle(byte[] encryptedImage, byte[] nonce, byte[] authTag, UUID deviceId);
}
