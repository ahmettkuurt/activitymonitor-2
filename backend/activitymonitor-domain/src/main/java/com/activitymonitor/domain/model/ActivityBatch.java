package com.activitymonitor.domain.model;

import lombok.Builder;
import lombok.Value;

import java.util.List;
import java.util.UUID;

/**
 * Ajan tarafından toplu gönderilen aktivite kayıtları.
 */
@Value
@Builder
public class ActivityBatch {

    UUID deviceId;
    List<ActivityRecord> records;

    public int size() {
        return records != null ? records.size() : 0;
    }
}
