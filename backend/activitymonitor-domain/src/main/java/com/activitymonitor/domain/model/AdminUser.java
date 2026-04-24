package com.activitymonitor.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

/**
 * Yönetici kullanıcı domain modeli.
 * Web paneline JWT ile giriş yapan yöneticileri temsil eder.
 */
@Value
@Builder(toBuilder = true)
public class AdminUser {

    UUID id;
    String username;
    String passwordHash;  // BCrypt hash
    String email;
    AdminRole role;
    boolean active;
    Instant createdAt;
    Instant lastLoginAt;

    public enum AdminRole {
        SUPER_ADMIN,  // Tüm yetkiler
        ADMIN,        // Cihaz ve aktivite görüntüleme
        VIEWER        // Yalnızca okuma
    }
}
