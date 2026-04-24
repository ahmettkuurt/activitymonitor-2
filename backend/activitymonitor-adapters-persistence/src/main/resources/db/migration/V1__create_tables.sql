-- ActivityMonitor V1 - Temel tablolar
-- Flyway migration

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Cihazlar tablosu
CREATE TABLE devices (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    hostname VARCHAR(255) NOT NULL,
    operating_system VARCHAR(100),
    agent_version VARCHAR(50),
    registered_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    last_heartbeat TIMESTAMPTZ,
    status VARCHAR(20) NOT NULL DEFAULT 'OFFLINE'
);

CREATE INDEX idx_devices_heartbeat ON devices(last_heartbeat);
CREATE INDEX idx_devices_status ON devices(status);

-- Aktivite kayıtları tablosu
CREATE TABLE activity_records (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    device_id UUID NOT NULL REFERENCES devices(id) ON DELETE CASCADE,
    application_name VARCHAR(255) NOT NULL,
    window_title TEXT,
    started_at TIMESTAMPTZ NOT NULL,
    ended_at TIMESTAMPTZ NOT NULL,
    keystroke_count INTEGER DEFAULT 0,
    mouse_click_count INTEGER DEFAULT 0,
    mouse_scroll_count INTEGER DEFAULT 0,
    afk_during_session BOOLEAN DEFAULT FALSE
);

CREATE INDEX idx_activity_device_time ON activity_records(device_id, started_at DESC);
CREATE INDEX idx_activity_app_name ON activity_records(application_name);

-- Ekran görüntüleri tablosu
CREATE TABLE screenshots (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    device_id UUID NOT NULL REFERENCES devices(id) ON DELETE CASCADE,
    captured_at TIMESTAMPTZ NOT NULL,
    storage_path TEXT NOT NULL,
    size_bytes INTEGER,
    nonce BYTEA NOT NULL,
    auth_tag BYTEA NOT NULL
);

CREATE INDEX idx_screenshots_device_time ON screenshots(device_id, captured_at DESC);

-- Admin kullanıcılar tablosu
CREATE TABLE admin_users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    role VARCHAR(20) NOT NULL DEFAULT 'VIEWER',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    last_login_at TIMESTAMPTZ
);

-- Yaşam döngüsü olayları tablosu
CREATE TABLE lifecycle_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    device_id UUID NOT NULL REFERENCES devices(id) ON DELETE CASCADE,
    event_type VARCHAR(50) NOT NULL,
    agent_version VARCHAR(50),
    operating_system VARCHAR(100),
    occurred_at TIMESTAMPTZ NOT NULL,
    details TEXT
);

CREATE INDEX idx_lifecycle_device ON lifecycle_events(device_id, occurred_at DESC);
