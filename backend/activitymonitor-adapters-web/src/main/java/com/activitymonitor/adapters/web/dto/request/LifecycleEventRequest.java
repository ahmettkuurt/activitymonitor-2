package com.activitymonitor.adapters.web.dto.request;

import com.activitymonitor.domain.model.LifecycleEvent;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class LifecycleEventRequest {

    @NotNull
    private UUID deviceId;

    @NotNull
    private LifecycleEvent.EventType eventType;

    private String agentVersion;
    private String operatingSystem;
    private String hostname;
    private String details;

    public LifecycleEvent toDomain() {
        return LifecycleEvent.builder()
                .deviceId(deviceId)
                .eventType(eventType)
                .agentVersion(agentVersion)
                .operatingSystem(operatingSystem)
                .occurredAt(Instant.now())
                .details(details)
                .build();
    }
}
