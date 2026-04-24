import { useState } from 'react'
import { Link } from 'react-router-dom'
import { Monitor, Search, Camera, BarChart2, WifiOff } from 'lucide-react'
import { useDevices } from '@/hooks/useDevices'
import DeviceStatusBadge from '@/components/devices/DeviceStatusBadge'
import { formatDistanceToNow } from 'date-fns'
import { tr } from 'date-fns/locale'
import type { DeviceStatus } from '@/types'

const STATUS_FILTERS: { label: string; value: DeviceStatus | 'ALL' }[] = [
  { label: 'Tümü', value: 'ALL' },
  { label: 'Çevrimiçi', value: 'ONLINE' },
  { label: 'Uyarı', value: 'WARNING' },
  { label: 'Kritik', value: 'CRITICAL' },
  { label: 'Çevrimdışı', value: 'OFFLINE' },
]

export default function DevicesPage() {
  const { data: devices, isLoading } = useDevices()
  const [search, setSearch] = useState('')
  const [statusFilter, setStatusFilter] = useState<DeviceStatus | 'ALL'>('ALL')

  const filtered = devices?.filter((d) => {
    const matchSearch =
      d.hostname.toLowerCase().includes(search.toLowerCase()) ||
      d.operatingSystem?.toLowerCase().includes(search.toLowerCase())
    const matchStatus = statusFilter === 'ALL' || d.status === statusFilter
    return matchSearch && matchStatus
  })

  return (
    <div className="space-y-6 animate-fade-in">
      <div>
        <h1 className="text-2xl font-bold text-white">Cihazlar</h1>
        <p className="text-slate-400 text-sm mt-1">
          {devices?.length ?? 0} cihaz kayıtlı
        </p>
      </div>

      {/* Filtreler */}
      <div className="flex flex-col sm:flex-row gap-3">
        <div className="relative flex-1">
          <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
          <input
            type="text"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Hostname veya işletim sistemi ara..."
            className="input pl-10"
          />
        </div>
        <div className="flex gap-2 flex-wrap">
          {STATUS_FILTERS.map(({ label, value }) => (
            <button
              key={value}
              onClick={() => setStatusFilter(value)}
              className={
                statusFilter === value
                  ? 'btn-primary text-xs px-3 py-1.5'
                  : 'btn-secondary text-xs px-3 py-1.5'
              }
            >
              {label}
            </button>
          ))}
        </div>
      </div>

      {/* Cihaz tablosu */}
      <div className="card p-0 overflow-hidden">
        <table className="w-full">
          <thead>
            <tr className="border-b border-slate-700">
              <th className="text-left text-xs font-medium text-slate-400 px-6 py-3">Cihaz</th>
              <th className="text-left text-xs font-medium text-slate-400 px-6 py-3 hidden md:table-cell">
                İşletim Sistemi
              </th>
              <th className="text-left text-xs font-medium text-slate-400 px-6 py-3 hidden lg:table-cell">
                Ajan Versiyonu
              </th>
              <th className="text-left text-xs font-medium text-slate-400 px-6 py-3">Durum</th>
              <th className="text-left text-xs font-medium text-slate-400 px-6 py-3 hidden sm:table-cell">
                Son Heartbeat
              </th>
              <th className="text-right text-xs font-medium text-slate-400 px-6 py-3">İşlemler</th>
            </tr>
          </thead>
          <tbody>
            {isLoading && (
              <tr>
                <td colSpan={6} className="text-center py-12 text-slate-500">
                  <div className="flex items-center justify-center gap-2">
                    <svg className="animate-spin w-4 h-4" viewBox="0 0 24 24" fill="none">
                      <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" />
                      <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" />
                    </svg>
                    Yükleniyor...
                  </div>
                </td>
              </tr>
            )}
            {!isLoading && filtered?.length === 0 && (
              <tr>
                <td colSpan={6} className="text-center py-12">
                  <div className="flex flex-col items-center text-slate-500">
                    <WifiOff className="w-8 h-8 mb-2" />
                    <p className="text-sm">Cihaz bulunamadı</p>
                  </div>
                </td>
              </tr>
            )}
            {filtered?.map((device) => (
              <tr
                key={device.id}
                className="border-b border-slate-700/50 hover:bg-slate-700/20 transition-colors"
              >
                <td className="px-6 py-4">
                  <div className="flex items-center gap-3">
                    <Monitor className="w-4 h-4 text-slate-400 shrink-0" />
                    <div>
                      <p className="text-sm font-medium text-white">{device.hostname}</p>
                      <p className="text-xs text-slate-500 font-mono">
                        {device.id.substring(0, 8)}…
                      </p>
                    </div>
                  </div>
                </td>
                <td className="px-6 py-4 hidden md:table-cell">
                  <span className="text-sm text-slate-300">{device.operatingSystem ?? '—'}</span>
                </td>
                <td className="px-6 py-4 hidden lg:table-cell">
                  <span className="text-xs font-mono text-slate-400 bg-slate-700 px-2 py-0.5 rounded">
                    v{device.agentVersion ?? '—'}
                  </span>
                </td>
                <td className="px-6 py-4">
                  <DeviceStatusBadge status={device.status} />
                </td>
                <td className="px-6 py-4 hidden sm:table-cell">
                  <span className="text-xs text-slate-400">
                    {device.lastHeartbeat
                      ? formatDistanceToNow(new Date(device.lastHeartbeat), {
                          addSuffix: true,
                          locale: tr,
                        })
                      : '—'}
                  </span>
                </td>
                <td className="px-6 py-4">
                  <div className="flex items-center justify-end gap-2">
                    <Link
                      to={`/devices/${device.id}`}
                      className="text-xs text-blue-400 hover:text-blue-300 flex items-center gap-1"
                    >
                      <BarChart2 className="w-3.5 h-3.5" />
                      Detay
                    </Link>
                    <Link
                      to={`/devices/${device.id}/screenshots`}
                      className="text-xs text-slate-400 hover:text-slate-200 flex items-center gap-1"
                    >
                      <Camera className="w-3.5 h-3.5" />
                      Ekranlar
                    </Link>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
