import { useQuery } from '@tanstack/react-query'
import { dashboardApi } from '@/services/api'

export function useDashboardStats() {
  return useQuery({
    queryKey: ['dashboard', 'stats'],
    queryFn: dashboardApi.getStats,
    refetchInterval: 30_000,
  })
}

export function useDashboardSummaries() {
  return useQuery({
    queryKey: ['dashboard', 'summaries'],
    queryFn: dashboardApi.getAllSummaries,
    refetchInterval: 60_000,
  })
}
