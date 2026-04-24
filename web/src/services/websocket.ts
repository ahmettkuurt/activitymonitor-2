import { Client, IMessage } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import type { ActivityEvent, DeviceStatusEvent } from '@/types'

type ActivityCallback = (event: ActivityEvent) => void
type DeviceStatusCallback = (event: DeviceStatusEvent) => void

/**
 * STOMP over WebSocket servisi.
 * Spring Boot WebSocket endpoint'ine bağlanır.
 */
class WebSocketService {
  private client: Client | null = null
  private activityCallbacks: Set<ActivityCallback> = new Set()
  private deviceStatusCallbacks: Set<DeviceStatusCallback> = new Set()
  private reconnectDelay = 5000

  connect(accessToken: string): void {
    if (this.client?.connected) return

    this.client = new Client({
      webSocketFactory: () => new SockJS('/ws'),
      connectHeaders: {
        Authorization: `Bearer ${accessToken}`,
      },
      reconnectDelay: this.reconnectDelay,
      heartbeatIncoming: 4000,
      heartbeatOutgoing: 4000,
      onConnect: () => {
        console.log('[WebSocket] Bağlandı')
        this.subscribeToTopics()
      },
      onDisconnect: () => {
        console.log('[WebSocket] Bağlantı kesildi')
      },
      onStompError: (frame) => {
        console.error('[WebSocket] STOMP hatası:', frame)
      },
    })

    this.client.activate()
  }

  disconnect(): void {
    this.client?.deactivate()
    this.client = null
  }

  private subscribeToTopics(): void {
    if (!this.client?.connected) return

    // Aktivite güncellemeleri
    this.client.subscribe('/topic/activity', (message: IMessage) => {
      try {
        const event: ActivityEvent = JSON.parse(message.body)
        this.activityCallbacks.forEach((cb) => cb(event))
      } catch (e) {
        console.error('[WebSocket] Activity parse hatası:', e)
      }
    })

    // Cihaz durum güncellemeleri
    this.client.subscribe('/topic/devices', (message: IMessage) => {
      try {
        const event: DeviceStatusEvent = JSON.parse(message.body)
        this.deviceStatusCallbacks.forEach((cb) => cb(event))
      } catch (e) {
        console.error('[WebSocket] Device status parse hatası:', e)
      }
    })
  }

  onActivity(callback: ActivityCallback): () => void {
    this.activityCallbacks.add(callback)
    return () => this.activityCallbacks.delete(callback)
  }

  onDeviceStatus(callback: DeviceStatusCallback): () => void {
    this.deviceStatusCallbacks.add(callback)
    return () => this.deviceStatusCallbacks.delete(callback)
  }

  get isConnected(): boolean {
    return this.client?.connected ?? false
  }
}

export const wsService = new WebSocketService()
