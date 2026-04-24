-- ActivityMonitor V2 - Varsayılan admin kullanıcısı
-- Şifre: Admin@123 (BCrypt hash)
-- UYARI: Production'da bu şifreyi değiştirin!

INSERT INTO admin_users (id, username, password_hash, email, role, active, created_at)
VALUES (
    gen_random_uuid(),
    'admin',
    '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj/RK.s5uO.G',
    'admin@activitymonitor.corp',
    'SUPER_ADMIN',
    TRUE,
    NOW()
);
