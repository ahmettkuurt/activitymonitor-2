package com.activitymonitor.adapters.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "screenshots",
       indexes = {
           @Index(name = "idx_screenshots_device_time", columnList = "device_id, captured_at DESC")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScreenshotEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "UUID")
    private UUID id;

    @Column(name = "device_id", nullable = false, columnDefinition = "UUID")
    private UUID deviceId;

    @Column(name = "captured_at", nullable = false)
    private Instant capturedAt;

    @Column(name = "storage_path", nullable = false)
    private String storagePath;  // s3://bucket/2025/.../id.enc

    @Column(name = "size_bytes")
    private long sizeBytes;

    @Column(nullable = false)
    private byte[] nonce;        // 96-bit AES-GCM nonce

    @Column(name = "auth_tag", nullable = false)
    private byte[] authTag;      // 128-bit authentication tag
}
