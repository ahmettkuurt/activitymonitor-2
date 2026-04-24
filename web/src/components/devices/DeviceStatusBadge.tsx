import { clsx } from 'clsx'
import type { DeviceStatus } from '@/types'

interface DeviceStatusBadgeProps {
  status: DeviceStatus
  showDot?: boolean
}

const statusConfig: Record<DeviceStatus, { label: string; className: string; dotClass: string }> = {
  ONLINE: {
    label: 'Çevrimiçi',
    className: 'badge-online',
    dotClass: 'status-dot-online',
  },
  WARNING: {
    label: 'Uyarı',
    className: 'badge-warning',
    dotClass: 'status-dot-warning',
  },
  CRITICAL: {
    label: 'Kritik',
    className: 'badge-critical',
    dotClass: 'status-dot-critical',
  },
  OFFLINE: {
    label: 'Çevrimdışı',
    className: 'badge-offline',
    dotClass: 'status-dot-offline',
  },
}

export default function DeviceStatusBadge({ status, showDot = true }: DeviceStatusBadgeProps) {
  const config = statusConfig[status]

  return (
    <span className={clsx('badge gap-1.5', config.className)}>
      {showDot && <span className={config.dotClass} />}
      {config.label}
    </span>
  )
}
