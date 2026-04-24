import { useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import { ArrowLeft, Camera, Clock, Keyboard, MousePointer, Zap } from 'lucide-react'
import { useDevice, useDeviceSummary } from '@/hooks/useDevices'
import { useQuery } from '@tanstack/react-query'
import { activityApi } from '@/services/api'
import DeviceStatusBadge from '@/components/devices/DeviceStatusBadge'
import AppUsageChart from '@/components/charts/AppUsageChart'
import ProductivityGauge from '@/components/charts/ProductivityGauge'
import { format, subDays, startOfDay, endOfDay } from 'date-fns'
import { tr } from 'date-fns/locale'

export default function DeviceDetailPage() {
  const { deviceId } = useParams<{ deviceId: string }>()
  const [dateRange, setDateRange] = useState<'today' | '7d' | '30d'>('today')

  const now = new Date()
  const ranges = {
    today: { from: startOfDay(now).toISOString(), to: endOfDay(now).toISOString() },
    '7d': { from: subDays(now, 7).toISOString(), to: now.toISOString() },
    '30d': { from: subDays(now, 30).toISOString(), to: now.toISOString() },
  }
  const { from, to } = ranges[dateRange]

  const { data: device, isLoading: deviceLoading } = useDevice(deviceId!)
  const { data: summary } = useDeviceSummary(deviceId!, from, to)
  const { data: activities } = useQuery({
    queryKey: ['activities', deviceId, from, to],
    queryFn: () => activityApi.getRecords({ deviceId: deviceId!, from, to, size: 50 }),
    enabled: !!deviceId,
  })

  if (deviceLoading) {
    return (
      <div className="flex items-center justify-center py-20 text-slate-500">
        Yükleniyor...
      </div>
    )
  }

  if (!device) {
    return (
      <div className="text-center py-20 text-slate-500">
        Cihaz bulunamadı
      </div>
    )
  }

  return (
    <div className="space-y-6 animate-fade-in">
      {/* Başlık */}
      <div className="flex items-center gap-4">
        <Link to="/devices" className="text-slate-400 hover:text-slate-200">
          <ArrowLeft className="w-5 h-5" />
        </Link>
        <div className="flex-1">
          <div className="flex items-center gap-3">
            <h1 className="text-2xl font-bold text-white">{device.hostname}</h1>
            <DeviceStatusBadge status={device.status} />
          </div>
          <p className="text-slate-400 text-sm mt-0.5">
            {device.operatingSystem} · Ajan v{device.agentVersion}
          </p>
        </div>
        <Link
          to={`/devices/${deviceId}/screenshots`}
          className="btn-secondary flex items-center gap-2 text-sm"
        >
          <Camera className="w-4 h-4" />
          Ekran Görüntüleri
        </Link>
      </div>

      {/* Tarih filtresi */}
      <div className="flex gap-2">
        {(['today', '7d', '30d'] as const).map((range) => (
          <button
            key={range}
            onClick={() => setDateRange(range)}
            className={dateRange === range ? 'btn-primary text-xs px-3 py-1.5' : 'btn-secondary text-xs px-3 py-1.5'}
          >
            {range === 'today' ? 'Bugün' : range === '7d' ? 'Son 7 Gün' : 'Son 30 Gün'}
          </button>
        ))}
      </div>

      {/* Özet kartları */}
      {summary && (
        <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
          <div className="card-sm">
            <div className="flex items-center gap-2 text-slate-400 text-xs mb-1">
              <Clock className="w-3.5 h-3.5" />
              Aktif Süre
            </div>
            <p className="text-xl font-bold text-white">
              {Math.floor(summary.totalActiveMinutes / 60)}s {summary.totalActiveMinutes % 60}dk
            </p>
          </div>
          <div className="card-sm">
            <div className="flex items-center gap-2 text-slate-400 text-xs mb-1">
              <Keyboard className="w-3.5 h-3.5" />
              Toplam Tuş
            </div>
            <p className="text-xl font-bold text-white">
              {summary.totalKeystrokes.toLocaleString('tr-TR')}
            </p>
          </div>
          <div className="card-sm">
            <div className="flex items-center gap-2 text-slate-400 text-xs mb-1">
              <MousePointer className="w-3.5 h-3.5" />
              Fare Tıklaması
            </div>
            <p className="text-xl font-bold text-white">
              {summary.totalMouseClicks.toLocaleString('tr-TR')}
            </p>
          </div>
          <div className="card-sm">
            <div className="flex items-center gap-2 text-slate-400 text-xs mb-1">
              <Zap className="w-3.5 h-3.5" />
              Ort. APM
            </div>
            <p className="text-xl font-bold text-white">
              {summary.averageApm.toFixed(1)}
            </p>
          </div>
        </div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Uygulama kullanımı */}
        <div className="lg:col-span-2 card">
          <h2 className="font-semibold text-white mb-4">Uygulama Kullanımı</h2>
          {summary ? (
            <AppUsageChart data={summary.appUsageMinutes} />
          ) : (
            <div className="flex items-center justify-center h-48 text-slate-500 text-sm">
              Veri yükleniyor...
            </div>
          )}
        </div>

        {/* Verimlilik skoru */}
        <div className="card flex flex-col items-center justify-center">
          <h2 className="font-semibold text-white mb-4 self-start">Verimlilik Skoru</h2>
          {summary ? (
            <ProductivityGauge score={summary.productivityScore} size="lg" />
          ) : (
            <div className="text-slate-500 text-sm">Veri yok</div>
          )}
          {summary && (
            <div className="mt-4 w-full space-y-2">
              <div className="flex justify-between text-xs">
                <span className="text-slate-400">Aktif</span>
                <span className="text-emerald-400">{summary.totalActiveMinutes}dk</span>
              </div>
              <div className="flex justify-between text-xs">
                <span className="text-slate-400">AFK</span>
                <span className="text-slate-400">{summary.totalAfkMinutes}dk</span>
              </div>
            </div>
          )}
        </div>
      </div>

      {/* Aktivite tablosu */}
      <div className="card p-0 overflow-hidden">
        <div className="px-6 py-4 border-b border-slate-700">
          <h2 className="font-semibold text-white">Son Aktiviteler</h2>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full">
            <thead>
              <tr className="border-b border-slate-700/50">
                <th className="text-left text-xs font-medium text-slate-400 px-6 py-3">Uygulama</th>
                <th className="text-left text-xs font-medium text-slate-400 px-6 py-3 hidden md:table-cell">
                  Pencere Başlığı
                </th>
                <th className="text-left text-xs font-medium text-slate-400 px-6 py-3">Başlangıç</th>
                <th className="text-left text-xs font-medium text-slate-400 px-6 py-3 hidden sm:table-cell">
                  Süre
                </th>
                <th className="text-left text-xs font-medium text-slate-400 px-6 py-3 hidden lg:table-cell">
                  Tuş / Tık
                </th>
              </tr>
            </thead>
            <tbody>
              {activities?.content.map((record) => (
                <tr
                  key={record.id}
                  className="border-b border-slate-700/30 hover:bg-slate-700/20 transition-colors"
                >
                  <td className="px-6 py-3">
                    <div className="flex items-center gap-2">
                      {record.afkDuringSession && (
                        <span className="text-xs text-slate-500 bg-slate-700 px-1.5 py-0.5 rounded">
                          AFK
                        </span>
                      )}
                      <span className="text-sm text-white">{record.applicationName}</span>
                    </div>
                  </td>
                  <td className="px-6 py-3 hidden md:table-cell">
                    <span className="text-xs text-slate-400 truncate max-w-xs block">
                      {record.windowTitle ?? '—'}
                    </span>
                  </td>
                  <td className="px-6 py-3">
                    <span className="text-xs text-slate-400 font-mono">
                      {format(new Date(record.startedAt), 'HH:mm:ss', { locale: tr })}
                    </span>
                  </td>
                  <td className="px-6 py-3 hidden sm:table-cell">
                    <span className="text-xs text-slate-400">
                      {record.durationMinutes.toFixed(1)}dk
                    </span>
                  </td>
                  <td className="px-6 py-3 hidden lg:table-cell">
                    <span className="text-xs text-slate-400">
                      {record.keystrokeCount} / {record.mouseClickCount}
                    </span>
                  </td>
                </tr>
              ))}
              {!activities?.content.length && (
                <tr>
                  <td colSpan={5} className="text-center py-8 text-slate-500 text-sm">
                    Bu dönem için aktivite kaydı yok
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  )
}
