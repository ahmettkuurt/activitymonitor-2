package com.activitymonitor.domain.port.out;

import com.activitymonitor.domain.model.Device;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Cihaz verisi depolama outbound portu.
 */
public interface DevicePort {

    Device saveOrUpdate(Device device);

    Optional<Device> findById(UUID deviceId);

    List<Device> findAll();

    void updateHeartbeat(UUID deviceId, Instant heartbeatTime);

    long countOfflineDevices(Instant since);
}
