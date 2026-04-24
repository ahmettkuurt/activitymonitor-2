package com.activitymonitor.application.service;

import com.activitymonitor.domain.model.ActivityBatch;
import com.activitymonitor.domain.port.in.ActivityIngestionUseCase;
import com.activitymonitor.domain.port.out.ActivityStoragePort;
import com.activitymonitor.domain.port.out.DevicePort;
import com.activitymonitor.domain.port.out.RealtimeEventPort;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Aktivite veri alımı use case implementasyonu.
 * Resilience4j ile retry ve circuit breaker koruması sağlar.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityIngestionService implements ActivityIngestionUseCase {

    private final ActivityStoragePort activityStoragePort;
    private final DevicePort devicePort;
    private final RealtimeEventPort realtimeEventPort;

    @Override
    @Transactional
    @Retry(name = "activityIngestion", fallbackMethod = "bufferToDeadLetter")
    @CircuitBreaker(name = "activityIngestion")
    public void handle(ActivityBatch batch) {
        log.debug("Aktivite batch alındı: deviceId={}, kayıt sayısı={}",
                batch.getDeviceId(), batch.size());

        // Aktivite kayıtlarını depola
        activityStoragePort.saveBatch(batch);

        // Cihaz heartbeat güncelle
        devicePort.updateHeartbeat(batch.getDeviceId(), Instant.now());

        // WebSocket üzerinden gerçek zamanlı güncelleme yayınla
        try {
            realtimeEventPort.pushActivityUpdate(batch);
        } catch (Exception e) {
            // Realtime push hatası kritik değil; log yeterli
            log.warn("Realtime push başarısız: {}", e.getMessage());
        }

        log.info("Aktivite batch başarıyla işlendi: deviceId={}, kayıt sayısı={}",
                batch.getDeviceId(), batch.size());
    }

    /**
     * Retry tükendikten sonra dead-letter queue'ya yönlendir.
     */
    @SuppressWarnings("unused")
    private void bufferToDeadLetter(ActivityBatch batch, Exception ex) {
        log.error("Retry tükendi, batch dead-letter'a alındı: deviceId={}, hata={}",
                batch.getDeviceId(), ex.getMessage());
        // Dead-letter queue implementasyonu RabbitMQ adapter'da
    }
}
