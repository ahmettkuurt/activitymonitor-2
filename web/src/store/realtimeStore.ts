import { create } from 'zustand'
import type { ActivityEvent, DeviceStatusEvent, DeviceStatus } from '@/types'

interface DeviceRealtimeState {
  status: DeviceStatus
  lastHeartbeat: string | null
  currentApp?: string
  windowTitle?: string
  keystrokeCount?: number
  mouseClickCount?: number
  lastUpdated: string
}

interface RealtimeState {
  deviceStates: Record<string, DeviceRealtimeState>
  recentActivity: ActivityEvent[]
  isConnected: boolean

  updateDeviceStatus: (event: DeviceStatusEvent) => void
  updateActivity: (event: ActivityEvent) => void
  setConnected: (connected: boolean) => void
}

const MAX_RECENT_ACTIVITY = 100

export const useRealtimeStore = create<RealtimeState>((set) => ({
  deviceStates: {},
  recentActivity: [],
  isConnected: false,

  updateDeviceStatus: (event) =>
    set((state) => ({
      deviceStates: {
        ...state.deviceStates,
        [event.deviceId]: {
          // Mevcut aktivite bilgilerini koru, yeni durum bilgilerini üzerine yaz
          ...state.deviceStates[event.deviceId],
          status: event.status,
          lastHeartbeat: event.lastHeartbeat,
          lastUpdated: event.timestamp,
        },
      },
    })),

  updateActivity: (event) =>
    set((state) => ({
      recentActivity: [event, ...state.recentActivity].slice(0, MAX_RECENT_ACTIVITY),
      deviceStates: {
        ...state.deviceStates,
        [event.deviceId]: {
          ...state.deviceStates[event.deviceId],
          currentApp: event.currentApp,
          windowTitle: event.windowTitle,
          keystrokeCount: event.keystrokeCount,
          mouseClickCount: event.mouseClickCount,
          lastUpdated: event.timestamp,
          status: state.deviceStates[event.deviceId]?.status ?? 'ONLINE',
          lastHeartbeat: state.deviceStates[event.deviceId]?.lastHeartbeat ?? null,
        },
      },
    })),

  setConnected: (connected) => set({ isConnected: connected }),
}))
