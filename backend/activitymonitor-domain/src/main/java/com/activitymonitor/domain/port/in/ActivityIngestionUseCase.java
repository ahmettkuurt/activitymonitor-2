package com.activitymonitor.domain.port.in;

import com.activitymonitor.domain.model.ActivityBatch;

/**
 * Ajan'dan gelen aktivite verilerini sisteme alan use case portu.
 */
public interface ActivityIngestionUseCase {

    /**
     * Ajan'dan gelen aktivite batch'ini işler ve depolar.
     *
     * @param batch Aktivite kayıtları topluluğu
     */
    void handle(ActivityBatch batch);
}
