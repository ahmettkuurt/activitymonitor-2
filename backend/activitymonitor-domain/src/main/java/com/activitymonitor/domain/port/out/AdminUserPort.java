package com.activitymonitor.domain.port.out;

import com.activitymonitor.domain.model.AdminUser;

import java.util.Optional;
import java.util.UUID;

/**
 * Yönetici kullanıcı depolama outbound portu.
 */
public interface AdminUserPort {

    Optional<AdminUser> findByUsername(String username);

    Optional<AdminUser> findById(UUID id);

    AdminUser save(AdminUser adminUser);

    void updateLastLogin(UUID userId);
}
