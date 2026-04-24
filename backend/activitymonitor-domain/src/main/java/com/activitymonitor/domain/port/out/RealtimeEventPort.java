package com.activitymonitor.domain.port.out;

import com.activitymonitor.domain.model.ActivityBatch;
import com.activitymonitor.domain.model.Device;

/**
 * Gerçek zamanlı olay yayınlama outbound portu.
 * WebSocket üzerinden React paneline anlık güncellemeler gönderir.
 */
public interface RealtimeEventPort {

    /**
     * Aktivite güncellemesini bağlı tüm web istemcilerine yayınlar.
     */
    void pushActivityUpdate(ActivityBatch batch);

    /**
     * Cihaz durum değişikliğini yayınlar.
     */
    void pushDeviceStatusUpdate(Device device);
}
