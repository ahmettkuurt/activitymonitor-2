package com.activitymonitor.domain.port.in;

import com.activitymonitor.domain.model.LifecycleEvent;

/**
 * Ajan yaşam döngüsü olaylarını işleyen use case portu.
 */
public interface LifecycleUseCase {

    /**
     * Ajan başlatma/durdurma/hata olayını işler.
     * Cihazı kayıt eder veya günceller, heartbeat'i günceller.
     *
     * @param event Yaşam döngüsü olayı
     */
    void handle(LifecycleEvent event);
}
