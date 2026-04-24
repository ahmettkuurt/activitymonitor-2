import { useQuery } from '@tanstack/react-query'
import { deviceApi } from '@/services/api'

export const DEVICES_QUERY_KEY = ['devices'] as const

export function useDevices() {
  return useQuery({
    queryKey: DEVICES_QUERY_KEY,
    queryFn: deviceApi.getAll,
    refetchInterval: 30_000, // 30 saniyede bir yenile
  })
}

export function useDevice(deviceId: string) {
  return useQuery({
    queryKey: ['devices', deviceId],
    queryFn: () => deviceApi.getById(deviceId),
    enabled: !!deviceId,
  })
}

export function useDeviceSummary(deviceId: string, from: string, to: string) {
  return useQuery({
    queryKey: ['devices', deviceId, 'summary', from, to],
    queryFn: () => deviceApi.getSummary(deviceId, from, to),
    enabled: !!deviceId && !!from && !!to,
    staleTime: 60_000,
  })
}
