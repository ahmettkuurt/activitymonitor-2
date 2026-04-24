package com.activitymonitor.adapters.web.dto.request;

import com.activitymonitor.domain.model.ActivityBatch;
import com.activitymonitor.domain.model.ActivityRecord;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Data
public class ActivityBatchRequest {

    @NotNull
    private UUID deviceId;

    @NotEmpty
    @Valid
    private List<ActivityRecordDto> records;

    @Data
    public static class ActivityRecordDto {
        @NotNull
        private UUID id;
        @NotNull
        private String applicationName;
        private String windowTitle;
        @NotNull
        private Instant startedAt;
        @NotNull
        private Instant endedAt;
        private int keystrokeCount;
        private int mouseClickCount;
        private int mouseScrollCount;
        private boolean afkDuringSession;
    }

    public ActivityBatch toDomain(UUID deviceId) {
        List<ActivityRecord> domainRecords = records.stream()
                .map(r -> ActivityRecord.builder()
                        .id(r.getId())
                        .deviceId(deviceId)
                        .applicationName(r.getApplicationName())
                        .windowTitle(r.getWindowTitle())
                        .startedAt(r.getStartedAt())
                        .endedAt(r.getEndedAt())
                        .keystrokeCount(r.getKeystrokeCount())
                        .mouseClickCount(r.getMouseClickCount())
                        .mouseScrollCount(r.getMouseScrollCount())
                        .afkDuringSession(r.isAfkDuringSession())
                        .build())
                .collect(Collectors.toList());

        return ActivityBatch.builder()
                .deviceId(deviceId)
                .records(domainRecords)
                .build();
    }
}
