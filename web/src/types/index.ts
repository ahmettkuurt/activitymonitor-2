// ============================================================
// ActivityMonitor - TypeScript Type Tanımları
// ============================================================

export type DeviceStatus = 'ONLINE' | 'WARNING' | 'CRITICAL' | 'OFFLINE'

export interface Device {
  id: string
  hostname: string
  operatingSystem: string
  agentVersion: string
  registeredAt: string
  lastHeartbeat: string | null
  status: DeviceStatus
}

export interface ActivityRecord {
  id: string
  deviceId: string
  applicationName: string
  windowTitle: string | null
  startedAt: string
  endedAt: string
  keystrokeCount: number
  mouseClickCount: number
  mouseScrollCount: number
  afkDuringSession: boolean
  durationMinutes: number
  actionsPerMinute?: number
}

export interface AppUsageEntry {
  applicationName: string
  totalMinutes: number
  percentage: number
}

export interface ActivitySummary {
  deviceId: string
  from: string
  to: string
  totalActiveMinutes: number
  totalAfkMinutes: number
  totalKeystrokes: number
  totalMouseClicks: number
  productivityScore: number
  averageApm: number
  appUsageMinutes: Record<string, number>
  topApps: AppUsageEntry[]
}

export interface Screenshot {
  id: string
  deviceId: string
  capturedAt: string
  sizeBytes: number
}

/**
 * Ekran görüntüsü indirme bilgisi.
 * Backend ScreenshotDownloadResponse ile uyumlu.
 * nonceBase64 ve authTagBase64 tarayıcı tarafı WebCrypto deşifre için kullanılır.
 */
export interface ScreenshotDownload {
  screenshotId: string
  presignedUrl: string
  expiresAt: string
  nonceBase64: string
  authTagBase64: string
}

export interface AdminUser {
  id: string
  username: string
  email: string
  role: 'SUPER_ADMIN' | 'ADMIN' | 'VIEWER'
  active: boolean
  createdAt: string
  lastLoginAt: string | null
}

export interface LoginRequest {
  username: string
  password: string
}

export interface TokenResponse {
  accessToken: string
  refreshToken: string
  expiresIn: number
  tokenType: string
}

export interface ApiError {
  status: number
  error: string
  message: string
  timestamp: string
  path: string
}

// WebSocket realtime event tipleri
export interface ActivityEvent {
  deviceId: string
  recordCount: number
  timestamp: string
  currentApp?: string
  windowTitle?: string
  keystrokeCount?: number
  mouseClickCount?: number
}

export interface DeviceStatusEvent {
  deviceId: string
  hostname: string
  status: DeviceStatus
  lastHeartbeat: string | null
  timestamp: string
}

// Dashboard özet istatistikleri
export interface DashboardStats {
  totalDevices: number
  onlineDevices: number
  offlineDevices: number
  warningDevices: number
  totalActiveMinutesToday: number
  averageProductivityScore: number
  totalScreenshotsToday: number
}

// Pagination
export interface PaginatedResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

// Filtre parametreleri
export interface ActivityQueryParams {
  deviceId: string
  from: string
  to: string
  page?: number
  size?: number
}

export interface ScreenshotQueryParams {
  deviceId: string
  from: string
  to: string
  page?: number
  size?: number
}

// WebSocket bağlantı durumu
export type WebSocketStatus = 'CONNECTING' | 'CONNECTED' | 'DISCONNECTED' | 'ERROR'
