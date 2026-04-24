package com.activitymonitor.domain.port.in;

import com.activitymonitor.domain.model.Screenshot;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Ekran görüntüsü sorgulama use case portu (Admin panel için).
 */
public interface ScreenshotQueryUseCase {

    /**
     * Belirli cihaz ve zaman aralığı için ekran görüntüsü listesi döner.
     */
    List<Screenshot> listByDevice(UUID deviceId, Instant from, Instant to, int page, int size);

    /**
     * Ekran görüntüsü indirme bilgisi döner (presigned URL + nonce + authTag).
     */
    Screenshot.DecryptionInfo getDownloadInfo(UUID screenshotId);
}
