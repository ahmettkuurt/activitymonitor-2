package com.activitymonitor.adapters.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "devices")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeviceEntity {

    @Id
    @Column(columnDefinition = "UUID")
    private UUID id;

    @Column(nullable = false)
    private String hostname;

    @Column(name = "operating_system")
    private String operatingSystem;

    @Column(name = "agent_version")
    private String agentVersion;

    @Column(name = "registered_at", nullable = false)
    private Instant registeredAt;

    @Column(name = "last_heartbeat")
    private Instant lastHeartbeat;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private StatusEnum status;

    public enum StatusEnum {
        ONLINE, WARNING, CRITICAL, OFFLINE
    }
}
