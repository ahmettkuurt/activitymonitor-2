package com.activitymonitor.adapters.persistence.adapter;

import com.activitymonitor.adapters.persistence.entity.DeviceEntity;
import com.activitymonitor.adapters.persistence.repository.DeviceRepository;
import com.activitymonitor.domain.model.Device;
import com.activitymonitor.domain.port.out.DevicePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaDeviceAdapter implements DevicePort {

    private final DeviceRepository deviceRepository;

    @Override
    public Device saveOrUpdate(Device device) {
        DeviceEntity entity = toEntity(device);
        return toDomain(deviceRepository.save(entity));
    }

    @Override
    public Optional<Device> findById(UUID deviceId) {
        return deviceRepository.findById(deviceId).map(this::toDomain);
    }

    @Override
    public List<Device> findAll() {
        return deviceRepository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void updateHeartbeat(UUID deviceId, Instant heartbeatTime) {
        deviceRepository.updateHeartbeat(deviceId, heartbeatTime);
    }

    @Override
    public long countOfflineDevices(Instant since) {
        return deviceRepository.countOfflineDevices(since);
    }

    private DeviceEntity toEntity(Device device) {
        return DeviceEntity.builder()
                .id(device.getId())
                .hostname(device.getHostname() != null ? device.getHostname() : "unknown")
                .operatingSystem(device.getOperatingSystem())
                .agentVersion(device.getAgentVersion())
                .registeredAt(device.getRegisteredAt() != null ? device.getRegisteredAt() : Instant.now())
                .lastHeartbeat(device.getLastHeartbeat())
                .status(DeviceEntity.StatusEnum.valueOf(
                        device.computeStatus().name()))
                .build();
    }

    private Device toDomain(DeviceEntity entity) {
        return Device.builder()
                .id(entity.getId())
                .hostname(entity.getHostname())
                .operatingSystem(entity.getOperatingSystem())
                .agentVersion(entity.getAgentVersion())
                .registeredAt(entity.getRegisteredAt())
                .lastHeartbeat(entity.getLastHeartbeat())
                .status(Device.DeviceStatus.valueOf(entity.getStatus().name()))
                .build();
    }
}
