package com.activitymonitor.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

/**
 * Uç nokta cihazını temsil eden domain modeli.
 * mTLS sertifikasıyla kimliği doğrulanmış her cihaz bu modelle temsil edilir.
 */
@Value
@Builder(toBuilder = true)
public class Device {

    UUID id;
    String hostname;
    String operatingSystem;
    String agentVersion;
    Instant registeredAt;
    Instant lastHeartbeat;
    DeviceStatus status;

    public enum DeviceStatus {
        ONLINE,    // Son 3 dakika içinde heartbeat
        WARNING,   // 3-5 dakika sessizlik
        CRITICAL,  // 5-10 dakika sessizlik
        OFFLINE    // 10+ dakika sessizlik
    }

    /**
     * Son heartbeat'e göre cihaz durumunu hesaplar.
     */
    public DeviceStatus computeStatus() {
        if (lastHeartbeat == null) return DeviceStatus.OFFLINE;
        long minutesSilent = java.time.Duration.between(lastHeartbeat, Instant.now()).toMinutes();
        if (minutesSilent < 3) return DeviceStatus.ONLINE;
        if (minutesSilent < 5) return DeviceStatus.WARNING;
        if (minutesSilent < 10) return DeviceStatus.CRITICAL;
        return DeviceStatus.OFFLINE;
    }
}
