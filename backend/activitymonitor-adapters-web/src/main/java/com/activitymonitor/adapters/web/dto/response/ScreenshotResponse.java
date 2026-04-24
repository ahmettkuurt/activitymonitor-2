package com.activitymonitor.adapters.web.dto.response;

import com.activitymonitor.domain.model.Screenshot;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

@Value
@Builder
public class ScreenshotResponse {
    UUID id;
    UUID deviceId;
    Instant capturedAt;
    long sizeBytes;

    public static ScreenshotResponse from(Screenshot screenshot) {
        return ScreenshotResponse.builder()
                .id(screenshot.getId())
                .deviceId(screenshot.getDeviceId())
                .capturedAt(screenshot.getCapturedAt())
                .sizeBytes(screenshot.getSizeBytes())
                .build();
    }
}
