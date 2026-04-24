import { clsx } from 'clsx'
import type { LucideIcon } from 'lucide-react'

interface StatCardProps {
  title: string
  value: string | number
  subtitle?: string
  icon: LucideIcon
  trend?: 'up' | 'down' | 'neutral'
  trendValue?: string
  color?: 'blue' | 'emerald' | 'amber' | 'red' | 'purple'
}

const colorMap = {
  blue: 'bg-blue-600/20 text-blue-400 border-blue-600/30',
  emerald: 'bg-emerald-600/20 text-emerald-400 border-emerald-600/30',
  amber: 'bg-amber-600/20 text-amber-400 border-amber-600/30',
  red: 'bg-red-600/20 text-red-400 border-red-600/30',
  purple: 'bg-purple-600/20 text-purple-400 border-purple-600/30',
}

export default function StatCard({
  title,
  value,
  subtitle,
  icon: Icon,
  color = 'blue',
}: StatCardProps) {
  return (
    <div className="card hover:border-slate-600 transition-colors duration-150">
      <div className="flex items-start justify-between">
        <div className="flex-1">
          <p className="text-sm text-slate-400 font-medium">{title}</p>
          <p className="text-3xl font-bold text-white mt-1">{value}</p>
          {subtitle && (
            <p className="text-xs text-slate-500 mt-1">{subtitle}</p>
          )}
        </div>
        <div className={clsx('w-10 h-10 rounded-lg border flex items-center justify-center', colorMap[color])}>
          <Icon className="w-5 h-5" />
        </div>
      </div>
    </div>
  )
}
