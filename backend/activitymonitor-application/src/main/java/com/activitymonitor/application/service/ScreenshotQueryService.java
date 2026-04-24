package com.activitymonitor.application.service;

import com.activitymonitor.domain.exception.DeviceNotFoundException;
import com.activitymonitor.domain.model.Screenshot;
import com.activitymonitor.domain.port.in.ScreenshotQueryUseCase;
import com.activitymonitor.domain.port.out.ScreenshotStoragePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ScreenshotQueryService implements ScreenshotQueryUseCase {

    private final ScreenshotStoragePort screenshotStoragePort;

    @Override
    @Transactional(readOnly = true)
    public List<Screenshot> listByDevice(UUID deviceId, Instant from, Instant to, int page, int size) {
        return screenshotStoragePort.findByDeviceAndTimeRange(deviceId, from, to, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public Screenshot.DecryptionInfo getDownloadInfo(UUID screenshotId) {
        Screenshot screenshot = screenshotStoragePort.findById(screenshotId)
                .orElseThrow(() -> new DeviceNotFoundException(screenshotId));

        String presignedUrl = screenshotStoragePort.generatePresignedUrl(
                screenshot.getStoragePath(), 15);

        // screenshotId frontend ScreenshotDownload.screenshotId ile eşleşir
        return new Screenshot.DecryptionInfo(
                screenshot.getId(),
                presignedUrl,
                screenshot.getNonce(),
                screenshot.getAuthTag()
        );
    }
}
