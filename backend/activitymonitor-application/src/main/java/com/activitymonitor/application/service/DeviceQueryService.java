package com.activitymonitor.application.service;

import com.activitymonitor.domain.model.Device;
import com.activitymonitor.domain.port.in.DeviceQueryUseCase;
import com.activitymonitor.domain.port.out.DevicePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DeviceQueryService implements DeviceQueryUseCase {

    private final DevicePort devicePort;

    @Override
    @Transactional(readOnly = true)
    public List<Device> listAll() {
        return devicePort.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Device> getById(UUID deviceId) {
        return devicePort.findById(deviceId);
    }

    @Override
    @Transactional(readOnly = true)
    public long countOfflineDevices() {
        // 10 dakikadan fazla sessiz cihazlar çevrimdışı sayılır
        return devicePort.countOfflineDevices(Instant.now().minusSeconds(600));
    }
}
