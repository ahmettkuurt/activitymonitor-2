package com.activitymonitor.application.service;

import com.activitymonitor.domain.model.Device;
import com.activitymonitor.domain.model.LifecycleEvent;
import com.activitymonitor.domain.port.in.LifecycleUseCase;
import com.activitymonitor.domain.port.out.DevicePort;
import com.activitymonitor.domain.port.out.RealtimeEventPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Ajan yaşam döngüsü olayı işleme servisi.
 * Cihazı kayıt eder veya günceller.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LifecycleService implements LifecycleUseCase {

    private final DevicePort devicePort;
    private final RealtimeEventPort realtimeEventPort;

    @Override
    @Transactional
    public void handle(LifecycleEvent event) {
        log.info("Lifecycle event: deviceId={}, type={}",
                event.getDeviceId(), event.getEventType());

        // Cihazı bul veya oluştur
        Device device = devicePort.findById(event.getDeviceId())
                .map(existing -> existing.toBuilder()
                        .agentVersion(event.getAgentVersion())
                        .operatingSystem(event.getOperatingSystem())
                        .lastHeartbeat(event.getOccurredAt())
                        .status(Device.DeviceStatus.ONLINE)
                        .build())
                .orElseGet(() -> Device.builder()
                        .id(event.getDeviceId())
                        .hostname("unknown")
                        .agentVersion(event.getAgentVersion())
                        .operatingSystem(event.getOperatingSystem())
                        .registeredAt(event.getOccurredAt())
                        .lastHeartbeat(event.getOccurredAt())
                        .status(Device.DeviceStatus.ONLINE)
                        .build());

        Device saved = devicePort.saveOrUpdate(device);

        // Cihaz durumu değişikliğini WebSocket'e yayınla
        try {
            realtimeEventPort.pushDeviceStatusUpdate(saved);
        } catch (Exception e) {
            log.warn("Device status push başarısız: {}", e.getMessage());
        }
    }
}
