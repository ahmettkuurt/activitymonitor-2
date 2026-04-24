import { NavLink } from 'react-router-dom'
import { LayoutDashboard, Monitor, Activity } from 'lucide-react'
import { clsx } from 'clsx'
import { useRealtimeStore } from '@/store/realtimeStore'

const navItems = [
  { to: '/dashboard', icon: LayoutDashboard, label: 'Dashboard' },
  { to: '/devices', icon: Monitor, label: 'Cihazlar' },
]

export default function Sidebar() {
  const isConnected = useRealtimeStore((s) => s.isConnected)

  return (
    <aside className="w-64 bg-slate-800 border-r border-slate-700 flex flex-col">
      {/* Logo */}
      <div className="flex items-center gap-3 px-6 py-5 border-b border-slate-700">
        <div className="w-8 h-8 bg-blue-600 rounded-lg flex items-center justify-center">
          <Activity className="w-5 h-5 text-white" />
        </div>
        <div>
          <h1 className="font-semibold text-white text-sm">ActivityMonitor</h1>
          <p className="text-xs text-slate-400">v3.0.0</p>
        </div>
      </div>

      {/* Navigation */}
      <nav className="flex-1 px-3 py-4 space-y-1">
        {navItems.map(({ to, icon: Icon, label }) => (
          <NavLink
            key={to}
            to={to}
            className={({ isActive }) =>
              clsx(
                'flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm font-medium transition-colors duration-150',
                isActive
                  ? 'bg-blue-600/20 text-blue-400 border border-blue-600/30'
                  : 'text-slate-400 hover:text-slate-100 hover:bg-slate-700/50'
              )
            }
          >
            <Icon className="w-4 h-4" />
            {label}
          </NavLink>
        ))}
      </nav>

      {/* WebSocket status */}
      <div className="px-4 py-4 border-t border-slate-700">
        <div className="flex items-center gap-2 text-xs text-slate-400">
          <span
            className={clsx(
              'w-2 h-2 rounded-full',
              isConnected ? 'bg-emerald-400 animate-pulse' : 'bg-slate-500'
            )}
          />
          {isConnected ? 'Gerçek zamanlı bağlı' : 'Bağlantı yok'}
        </div>
      </div>
    </aside>
  )
}
