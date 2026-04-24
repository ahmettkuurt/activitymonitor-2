package com.activitymonitor.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

/**
 * Ajan yaşam döngüsü olayı (başlatma, durdurma, hata).
 */
@Value
@Builder
public class LifecycleEvent {

    UUID deviceId;
    EventType eventType;
    String agentVersion;
    String operatingSystem;
    Instant occurredAt;
    String details;

    public enum EventType {
        AGENT_START,
        AGENT_STOP,
        AGENT_ERROR,
        AGENT_UPDATE
    }
}
