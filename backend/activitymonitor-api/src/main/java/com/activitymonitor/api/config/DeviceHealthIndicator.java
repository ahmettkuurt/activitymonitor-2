package com.activitymonitor.api.config;

import com.activitymonitor.domain.port.in.DeviceQueryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

/**
 * Cihaz sağlık göstergesi.
 * Spring Boot Actuator /actuator/health endpoint'ine entegre olur.
 * Çevrimdışı cihaz varsa DOWN döner.
 */
@Component
@RequiredArgsConstructor
public class DeviceHealthIndicator implements HealthIndicator {

    private final DeviceQueryUseCase deviceQueryUseCase;

    @Override
    public Health health() {
        try {
            long offlineCount = deviceQueryUseCase.countOfflineDevices();
            long totalCount = deviceQueryUseCase.listAll().size();

            if (offlineCount > 0) {
                return Health.down()
                        .withDetail("offlineDevices", offlineCount)
                        .withDetail("totalDevices", totalCount)
                        .withDetail("message", offlineCount + " cihaz çevrimdışı (10+ dakika)")
                        .build();
            }

            return Health.up()
                    .withDetail("totalDevices", totalCount)
                    .withDetail("offlineDevices", 0)
                    .build();
        } catch (Exception e) {
            return Health.down()
                    .withException(e)
                    .build();
        }
    }
}
