package com.activitymonitor.adapters.web.dto.response;

import com.activitymonitor.domain.model.Device;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

@Value
@Builder
public class DeviceResponse {
    UUID id;
    String hostname;
    String operatingSystem;
    String agentVersion;
    Instant registeredAt;
    Instant lastHeartbeat;
    String status;

    public static DeviceResponse from(Device device) {
        return DeviceResponse.builder()
                .id(device.getId())
                .hostname(device.getHostname())
                .operatingSystem(device.getOperatingSystem())
                .agentVersion(device.getAgentVersion())
                .registeredAt(device.getRegisteredAt())
                .lastHeartbeat(device.getLastHeartbeat())
                .status(device.computeStatus().name())
                .build();
    }
}
