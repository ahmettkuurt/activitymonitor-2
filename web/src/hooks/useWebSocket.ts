import { useEffect } from 'react'
import { wsService } from '@/services/websocket'
import { useAuthStore } from '@/store/authStore'
import { useRealtimeStore } from '@/store/realtimeStore'

/**
 * WebSocket bağlantısını yöneten hook.
 * Kullanıcı giriş yaptığında bağlanır, çıkış yaptığında keser.
 */
export function useWebSocket() {
  const accessToken = useAuthStore((s) => s.accessToken)
  const isAuthenticated = useAuthStore((s) => s.isAuthenticated)
  const { updateActivity, updateDeviceStatus, setConnected } = useRealtimeStore()

  useEffect(() => {
    if (!isAuthenticated || !accessToken) {
      wsService.disconnect()
      setConnected(false)
      return
    }

    wsService.connect(accessToken)
    setConnected(true)

    const unsubActivity = wsService.onActivity(updateActivity)
    const unsubDevice = wsService.onDeviceStatus(updateDeviceStatus)

    return () => {
      unsubActivity()
      unsubDevice()
    }
  }, [isAuthenticated, accessToken, updateActivity, updateDeviceStatus, setConnected])

  return {
    isConnected: wsService.isConnected,
  }
}
