import { Monitor, Camera, Activity, AlertTriangle, WifiOff } from 'lucide-react'
import { useDashboardStats, useDashboardSummaries } from '@/hooks/useDashboard'
import { useDevices } from '@/hooks/useDevices'
import StatCard from '@/components/dashboard/StatCard'
import DeviceStatusBadge from '@/components/devices/DeviceStatusBadge'
import AppUsageChart from '@/components/charts/AppUsageChart'
import { useRealtimeStore } from '@/store/realtimeStore'
import { formatDistanceToNow } from 'date-fns'
import { tr } from 'date-fns/locale'
import { Link } from 'react-router-dom'

export default function DashboardPage() {
  const { data: stats, isLoading: statsLoading } = useDashboardStats()
  const { data: devices } = useDevices()
  const { data: summaries } = useDashboardSummaries()
  const recentActivity = useRealtimeStore((s) => s.recentActivity)

  // Tüm cihazların uygulama kullanımını birleştir
  const combinedAppUsage: Record<string, number> = {}
  summaries?.forEach((s) => {
    Object.entries(s.appUsageMinutes).forEach(([app, minutes]) => {
      combinedAppUsage[app] = (combinedAppUsage[app] ?? 0) + minutes
    })
  })

  return (
    <div className="space-y-6 animate-fade-in">
      {/* Başlık */}
      <div>
        <h1 className="text-2xl font-bold text-white">Dashboard</h1>
        <p className="text-slate-400 text-sm mt-1">Gerçek zamanlı aktivite özeti</p>
      </div>

      {/* İstatistik kartları */}
      <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4">
        <StatCard
          title="Toplam Cihaz"
          value={statsLoading ? '—' : (stats?.totalDevices ?? 0)}
          subtitle={`${stats?.onlineDevices ?? 0} çevrimiçi`}
          icon={Monitor}
          color="blue"
        />
        <StatCard
          title="Çevrimiçi"
          value={statsLoading ? '—' : (stats?.onlineDevices ?? 0)}
          subtitle="Son 5 dakika içinde aktif"
          icon={Activity}
          color="emerald"
        />
        <StatCard
          title="Uyarı / Kritik"
          value={statsLoading ? '—' : ((stats?.warningDevices ?? 0) + (stats?.offlineDevices ?? 0))}
          subtitle="Dikkat gerektiren cihazlar"
          icon={AlertTriangle}
          color="amber"
        />
        <StatCard
          title="Ekran Görüntüsü"
          value={statsLoading ? '—' : (stats?.totalScreenshotsToday ?? 0)}
          subtitle="Bugün yakalanan"
          icon={Camera}
          color="purple"
        />
      </div>

      <div className="grid grid-cols-1 xl:grid-cols-3 gap-6">
        {/* Cihaz listesi */}
        <div className="xl:col-span-2 card">
          <div className="flex items-center justify-between mb-4">
            <h2 className="font-semibold text-white">Cihazlar</h2>
            <Link to="/devices" className="text-xs text-blue-400 hover:text-blue-300">
              Tümünü gör →
            </Link>
          </div>
          <div className="space-y-2">
            {devices?.slice(0, 8).map((device) => (
              <Link
                key={device.id}
                to={`/devices/${device.id}`}
                className="flex items-center justify-between p-3 rounded-lg bg-slate-700/50 hover:bg-slate-700 transition-colors"
              >
                <div className="flex items-center gap-3">
                  <Monitor className="w-4 h-4 text-slate-400" />
                  <div>
                    <p className="text-sm font-medium text-white">{device.hostname}</p>
                    <p className="text-xs text-slate-400">{device.operatingSystem}</p>
                  </div>
                </div>
                <div className="flex items-center gap-3">
                  {device.lastHeartbeat && (
                    <span className="text-xs text-slate-500 hidden sm:block">
                      {formatDistanceToNow(new Date(device.lastHeartbeat), {
                        addSuffix: true,
                        locale: tr,
                      })}
                    </span>
                  )}
                  <DeviceStatusBadge status={device.status} />
                </div>
              </Link>
            ))}
            {(!devices || devices.length === 0) && (
              <div className="flex flex-col items-center py-8 text-slate-500">
                <WifiOff className="w-8 h-8 mb-2" />
                <p className="text-sm">Henüz cihaz yok</p>
              </div>
            )}
          </div>
        </div>

        {/* Uygulama kullanımı */}
        <div className="card">
          <h2 className="font-semibold text-white mb-4">En Çok Kullanılan Uygulamalar</h2>
          <AppUsageChart data={combinedAppUsage} maxItems={6} />
        </div>
      </div>

      {/* Gerçek zamanlı aktivite akışı */}
      {recentActivity.length > 0 && (
        <div className="card">
          <h2 className="font-semibold text-white mb-4">
            Gerçek Zamanlı Aktivite
            <span className="ml-2 text-xs text-emerald-400 bg-emerald-900/30 px-2 py-0.5 rounded-full">
              CANLI
            </span>
          </h2>
          <div className="space-y-1 max-h-48 overflow-y-auto">
            {recentActivity.slice(0, 20).map((event, i) => (
              <div
                key={i}
                className="flex items-center gap-3 text-xs py-1.5 px-2 rounded hover:bg-slate-700/30"
              >
                <span className="text-slate-500 font-mono w-20 shrink-0">
                  {new Date(event.timestamp).toLocaleTimeString('tr-TR')}
                </span>
                <span className="text-blue-400 truncate w-32 shrink-0">
                  {event.deviceId.substring(0, 8)}…
                </span>
                <span className="text-slate-300 truncate">
                  {event.currentApp ?? 'Bilinmiyor'}
                </span>
                {event.windowTitle && (
                  <span className="text-slate-500 truncate hidden md:block">
                    — {event.windowTitle}
                  </span>
                )}
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  )
}
