package com.activitymonitor.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

/**
 * Şifreli ekran görüntüsü metadata modeli.
 * Gerçek görüntü verisi S3/MinIO'da saklanır; burada yalnızca metadata tutulur.
 */
@Value
@Builder
public class Screenshot {

    UUID id;
    UUID deviceId;
    Instant capturedAt;
    String storagePath;   // s3://bucket/2025/.../id.enc
    long sizeBytes;
    byte[] nonce;         // 96-bit AES-GCM nonce
    byte[] authTag;       // 128-bit authentication tag

    /**
     * Tarayıcı tarafında deşifre için gerekli metadata.
     * screenshotId: Frontend ScreenshotDownload.screenshotId ile eşleşir.
     */
    public record DecryptionInfo(UUID screenshotId, String downloadUrl, byte[] nonce, byte[] authTag) {
        /**
         * Geriye dönük uyumluluk için 3-arg constructor.
         */
        public DecryptionInfo(String downloadUrl, byte[] nonce, byte[] authTag) {
            this(null, downloadUrl, nonce, authTag);
        }
    }
}
