import { useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import { ArrowLeft, Download, Camera, Lock } from 'lucide-react'
import { useDevice } from '@/hooks/useDevices'
import { useScreenshots, useScreenshotDownload } from '@/hooks/useScreenshots'
import { format, subDays, startOfDay, endOfDay } from 'date-fns'
import { tr } from 'date-fns/locale'
import { formatDistanceToNow } from 'date-fns'

export default function ScreenshotsPage() {
  const { deviceId } = useParams<{ deviceId: string }>()
  const [dateRange, setDateRange] = useState<'today' | '7d'>('today')
  const [page, setPage] = useState(0)

  const now = new Date()
  const ranges = {
    today: { from: startOfDay(now).toISOString(), to: endOfDay(now).toISOString() },
    '7d': { from: subDays(now, 7).toISOString(), to: now.toISOString() },
  }
  const { from, to } = ranges[dateRange]

  const { data: device } = useDevice(deviceId!)
  const { data: screenshots, isLoading } = useScreenshots({
    deviceId: deviceId!,
    from,
    to,
    page,
    size: 20,
  })
  const { mutate: downloadScreenshot, isPending: downloading } = useScreenshotDownload()

  return (
    <div className="space-y-6 animate-fade-in">
      {/* Başlık */}
      <div className="flex items-center gap-4">
        <Link to={`/devices/${deviceId}`} className="text-slate-400 hover:text-slate-200">
          <ArrowLeft className="w-5 h-5" />
        </Link>
        <div>
          <h1 className="text-2xl font-bold text-white">Ekran Görüntüleri</h1>
          <p className="text-slate-400 text-sm mt-0.5">
            {device?.hostname ?? deviceId}
          </p>
        </div>
      </div>

      {/* Şifreleme notu */}
      <div className="flex items-start gap-3 bg-blue-900/20 border border-blue-700/30 rounded-lg p-4">
        <Lock className="w-4 h-4 text-blue-400 mt-0.5 shrink-0" />
        <p className="text-sm text-blue-300">
          Tüm ekran görüntüleri AES-256-GCM ile şifrelenmiş olarak depolanmaktadır.
          İndirme bağlantıları 15 dakika geçerlidir.
        </p>
      </div>

      {/* Filtreler */}
      <div className="flex gap-2">
        {(['today', '7d'] as const).map((range) => (
          <button
            key={range}
            onClick={() => { setDateRange(range); setPage(0) }}
            className={dateRange === range ? 'btn-primary text-xs px-3 py-1.5' : 'btn-secondary text-xs px-3 py-1.5'}
          >
            {range === 'today' ? 'Bugün' : 'Son 7 Gün'}
          </button>
        ))}
      </div>

      {/* Ekran görüntüsü grid */}
      {isLoading ? (
        <div className="flex items-center justify-center py-20 text-slate-500">
          Yükleniyor...
        </div>
      ) : screenshots?.content.length === 0 ? (
        <div className="flex flex-col items-center py-20 text-slate-500">
          <Camera className="w-12 h-12 mb-3" />
          <p>Bu dönem için ekran görüntüsü yok</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
          {screenshots?.content.map((screenshot) => (
            <div key={screenshot.id} className="card-sm group relative">
              {/* Placeholder görsel */}
              <div className="w-full h-36 bg-slate-700 rounded-lg flex items-center justify-center mb-3 relative overflow-hidden">
                <div className="absolute inset-0 bg-gradient-to-br from-slate-700 to-slate-800" />
                <div className="relative flex flex-col items-center text-slate-500">
                  <Lock className="w-6 h-6 mb-1" />
                  <span className="text-xs">Şifreli</span>
                </div>
                {/* İndirme butonu */}
                <button
                  onClick={() => downloadScreenshot(screenshot.id)}
                  disabled={downloading}
                  className="absolute inset-0 bg-black/50 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center"
                >
                  <div className="bg-blue-600 rounded-lg p-2">
                    <Download className="w-5 h-5 text-white" />
                  </div>
                </button>
              </div>

              <div className="space-y-1">
                <p className="text-xs font-medium text-white">
                  {format(new Date(screenshot.capturedAt), 'dd MMM yyyy HH:mm:ss', { locale: tr })}
                </p>
                <p className="text-xs text-slate-400">
                  {formatDistanceToNow(new Date(screenshot.capturedAt), {
                    addSuffix: true,
                    locale: tr,
                  })}
                </p>
                <p className="text-xs text-slate-500">
                  {(screenshot.sizeBytes / 1024).toFixed(0)} KB
                </p>
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Pagination */}
      {screenshots && screenshots.totalPages > 1 && (
        <div className="flex items-center justify-center gap-2">
          <button
            onClick={() => setPage((p) => Math.max(0, p - 1))}
            disabled={page === 0}
            className="btn-secondary text-xs px-3 py-1.5 disabled:opacity-50"
          >
            Önceki
          </button>
          <span className="text-sm text-slate-400">
            {page + 1} / {screenshots.totalPages}
          </span>
          <button
            onClick={() => setPage((p) => Math.min(screenshots.totalPages - 1, p + 1))}
            disabled={page >= screenshots.totalPages - 1}
            className="btn-secondary text-xs px-3 py-1.5 disabled:opacity-50"
          >
            Sonraki
          </button>
        </div>
      )}
    </div>
  )
}
