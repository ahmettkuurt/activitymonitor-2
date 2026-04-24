import axios, { AxiosError, AxiosInstance } from 'axios'
import { useAuthStore } from '@/store/authStore'
import type {
  Device,
  ActivitySummary,
  ActivityRecord,
  Screenshot,
  ScreenshotDownload,
  TokenResponse,
  LoginRequest,
  DashboardStats,
  PaginatedResponse,
  ActivityQueryParams,
  ScreenshotQueryParams,
} from '@/types'

// ============================================================
// Axios instance
// ============================================================
const apiClient: AxiosInstance = axios.create({
  baseURL: '/api/v1',
  timeout: 30_000,
  headers: {
    'Content-Type': 'application/json',
  },
})

// Request interceptor - JWT token ekle
apiClient.interceptors.request.use((config) => {
  const token = useAuthStore.getState().accessToken
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// Response interceptor - 401 durumunda token yenile
apiClient.interceptors.response.use(
  (response) => response,
  async (error: AxiosError) => {
    const originalRequest = error.config as typeof error.config & { _retry?: boolean }

    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true

      try {
        const refreshToken = useAuthStore.getState().refreshToken
        if (!refreshToken) throw new Error('Refresh token yok')

        const response = await axios.post<TokenResponse>('/api/v1/auth/refresh', {
          refreshToken,
        })

        useAuthStore.getState().setTokens(
          response.data.accessToken,
          response.data.refreshToken
        )

        originalRequest.headers!.Authorization = `Bearer ${response.data.accessToken}`
        return apiClient(originalRequest)
      } catch {
        useAuthStore.getState().logout()
        window.location.href = '/login'
      }
    }

    return Promise.reject(error)
  }
)

// ============================================================
// Auth API
// ============================================================
export const authApi = {
  login: async (credentials: LoginRequest): Promise<TokenResponse> => {
    const { data } = await apiClient.post<TokenResponse>('/auth/login', credentials)
    return data
  },

  refresh: async (refreshToken: string): Promise<TokenResponse> => {
    const { data } = await apiClient.post<TokenResponse>('/auth/refresh', { refreshToken })
    return data
  },

  logout: async (): Promise<void> => {
    await apiClient.post('/auth/logout')
  },
}

// ============================================================
// Dashboard API
// ============================================================
export const dashboardApi = {
  getStats: async (): Promise<DashboardStats> => {
    const { data } = await apiClient.get<DashboardStats>('/admin/dashboard/stats')
    return data
  },

  getAllSummaries: async (): Promise<ActivitySummary[]> => {
    const { data } = await apiClient.get<ActivitySummary[]>('/admin/dashboard/summaries')
    return data
  },
}

// ============================================================
// Device API
// ============================================================
export const deviceApi = {
  getAll: async (): Promise<Device[]> => {
    const { data } = await apiClient.get<Device[]>('/admin/devices')
    return data
  },

  getById: async (deviceId: string): Promise<Device> => {
    const { data } = await apiClient.get<Device>(`/admin/devices/${deviceId}`)
    return data
  },

  getSummary: async (deviceId: string, from: string, to: string): Promise<ActivitySummary> => {
    const { data } = await apiClient.get<ActivitySummary>(
      `/admin/devices/${deviceId}/summary`,
      { params: { from, to } }
    )
    return data
  },
}

// ============================================================
// Activity API
// ============================================================
export const activityApi = {
  getRecords: async (params: ActivityQueryParams): Promise<PaginatedResponse<ActivityRecord>> => {
    const { data } = await apiClient.get<PaginatedResponse<ActivityRecord>>(
      `/admin/devices/${params.deviceId}/activities`,
      { params: { from: params.from, to: params.to, page: params.page ?? 0, size: params.size ?? 50 } }
    )
    return data
  },
}

// ============================================================
// Screenshot API
// ============================================================
export const screenshotApi = {
  getList: async (params: ScreenshotQueryParams): Promise<PaginatedResponse<Screenshot>> => {
    const { data } = await apiClient.get<PaginatedResponse<Screenshot>>(
      `/admin/devices/${params.deviceId}/screenshots`,
      { params: { from: params.from, to: params.to, page: params.page ?? 0, size: params.size ?? 20 } }
    )
    return data
  },

  getDownloadUrl: async (screenshotId: string): Promise<ScreenshotDownload> => {
    const { data } = await apiClient.get<ScreenshotDownload>(
      `/admin/screenshots/${screenshotId}/download`
    )
    return data
  },
}

export default apiClient
