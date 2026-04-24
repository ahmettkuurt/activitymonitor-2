package com.activitymonitor.domain.exception;

import java.util.UUID;

public class DeviceNotFoundException extends RuntimeException {

    public DeviceNotFoundException(UUID deviceId) {
        super("Cihaz bulunamadı: " + deviceId);
    }
}
