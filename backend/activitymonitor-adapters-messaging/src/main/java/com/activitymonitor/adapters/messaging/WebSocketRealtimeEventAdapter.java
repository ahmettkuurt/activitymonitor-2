package com.activitymonitor.adapters.messaging;

import com.activitymonitor.domain.model.ActivityBatch;
import com.activitymonitor.domain.model.Device;
import com.activitymonitor.domain.port.out.RealtimeEventPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * WebSocket üzerinden gerçek zamanlı olay yayınlama adaptörü.
 * STOMP protokolü ile React paneline anlık güncellemeler gönderir.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketRealtimeEventAdapter implements RealtimeEventPort {

    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public void pushActivityUpdate(ActivityBatch batch) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("deviceId", batch.getDeviceId().toString());
        payload.put("recordCount", batch.size());
        payload.put("timestamp", Instant.now().toString());

        if (!batch.getRecords().isEmpty()) {
            var latest = batch.getRecords().get(0);
            payload.put("currentApp", latest.getApplicationName());
            payload.put("windowTitle", latest.getWindowTitle());
            payload.put("keystrokeCount", latest.getKeystrokeCount());
            payload.put("mouseClickCount", latest.getMouseClickCount());
        }

        messagingTemplate.convertAndSend("/topic/activity", payload);
        log.debug("Activity update yayınlandı: deviceId={}", batch.getDeviceId());
    }

    @Override
    public void pushDeviceStatusUpdate(Device device) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("deviceId", device.getId().toString());
        payload.put("hostname", device.getHostname());
        payload.put("status", device.computeStatus().name());
        payload.put("lastHeartbeat", device.getLastHeartbeat() != null ?
                device.getLastHeartbeat().toString() : null);
        payload.put("timestamp", Instant.now().toString());

        messagingTemplate.convertAndSend("/topic/devices", payload);
        log.debug("Device status update yayınlandı: deviceId={}, status={}",
                device.getId(), device.computeStatus());
    }
}
