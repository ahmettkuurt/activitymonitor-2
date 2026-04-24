import { Link } from 'react-router-dom'
import { Home } from 'lucide-react'

export default function NotFoundPage() {
  return (
    <div className="flex flex-col items-center justify-center py-20 text-slate-500">
      <p className="text-6xl font-bold text-slate-700 mb-4">404</p>
      <p className="text-lg text-slate-400 mb-6">Sayfa bulunamadı</p>
      <Link to="/dashboard" className="btn-primary flex items-center gap-2">
        <Home className="w-4 h-4" />
        Dashboard'a Dön
      </Link>
    </div>
  )
}
