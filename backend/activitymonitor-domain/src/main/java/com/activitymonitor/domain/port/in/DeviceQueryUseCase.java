package com.activitymonitor.domain.port.in;

import com.activitymonitor.domain.model.Device;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Cihaz sorgulama use case portu (Admin panel için).
 */
public interface DeviceQueryUseCase {

    /**
     * Tüm kayıtlı cihazları döner.
     */
    List<Device> listAll();

    /**
     * ID'ye göre tekil cihaz döner.
     */
    Optional<Device> getById(UUID deviceId);

    /**
     * Çevrimdışı cihaz sayısını döner (HealthCheck için).
     */
    long countOfflineDevices();
}
