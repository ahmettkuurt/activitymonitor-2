package com.activitymonitor.adapters.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "activity_records",
       indexes = {
           @Index(name = "idx_activity_device_time", columnList = "device_id, started_at DESC")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActivityRecordEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "UUID")
    private UUID id;

    @Column(name = "device_id", nullable = false, columnDefinition = "UUID")
    private UUID deviceId;

    @Column(name = "application_name", nullable = false)
    private String applicationName;

    @Column(name = "window_title")
    private String windowTitle;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "ended_at", nullable = false)
    private Instant endedAt;

    @Column(name = "keystroke_count")
    private int keystrokeCount;

    @Column(name = "mouse_click_count")
    private int mouseClickCount;

    @Column(name = "mouse_scroll_count")
    private int mouseScrollCount;

    @Column(name = "afk_during_session")
    private boolean afkDuringSession;
}
