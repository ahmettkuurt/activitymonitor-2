package com.activitymonitor.adapters.persistence.adapter;

import com.activitymonitor.adapters.persistence.entity.AdminUserEntity;
import com.activitymonitor.adapters.persistence.repository.AdminUserRepository;
import com.activitymonitor.domain.model.AdminUser;
import com.activitymonitor.domain.port.out.AdminUserPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JpaAdminUserAdapter implements AdminUserPort {

    private final AdminUserRepository adminUserRepository;

    @Override
    public Optional<AdminUser> findByUsername(String username) {
        return adminUserRepository.findByUsername(username).map(this::toDomain);
    }

    @Override
    public Optional<AdminUser> findById(UUID id) {
        return adminUserRepository.findById(id).map(this::toDomain);
    }

    @Override
    public AdminUser save(AdminUser adminUser) {
        return toDomain(adminUserRepository.save(toEntity(adminUser)));
    }

    @Override
    public void updateLastLogin(UUID userId) {
        adminUserRepository.updateLastLogin(userId, Instant.now());
    }

    private AdminUser toDomain(AdminUserEntity entity) {
        return AdminUser.builder()
                .id(entity.getId())
                .username(entity.getUsername())
                .passwordHash(entity.getPasswordHash())
                .email(entity.getEmail())
                .role(AdminUser.AdminRole.valueOf(entity.getRole().name()))
                .active(entity.isActive())
                .createdAt(entity.getCreatedAt())
                .lastLoginAt(entity.getLastLoginAt())
                .build();
    }

    private AdminUserEntity toEntity(AdminUser user) {
        return AdminUserEntity.builder()
                .id(user.getId())
                .username(user.getUsername())
                .passwordHash(user.getPasswordHash())
                .email(user.getEmail())
                .role(AdminUserEntity.RoleEnum.valueOf(user.getRole().name()))
                .active(user.isActive())
                .createdAt(user.getCreatedAt() != null ? user.getCreatedAt() : Instant.now())
                .lastLoginAt(user.getLastLoginAt())
                .build();
    }
}
