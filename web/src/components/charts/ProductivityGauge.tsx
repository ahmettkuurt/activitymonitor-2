import { PieChart, Pie, Cell, ResponsiveContainer } from 'recharts'

interface ProductivityGaugeProps {
  score: number // 0-100
  size?: 'sm' | 'md' | 'lg'
}

function getScoreColor(score: number): string {
  if (score >= 80) return '#10b981' // emerald
  if (score >= 60) return '#3b82f6' // blue
  if (score >= 40) return '#f59e0b' // amber
  return '#ef4444'                  // red
}

function getScoreLabel(score: number): string {
  if (score >= 80) return 'Yüksek'
  if (score >= 60) return 'İyi'
  if (score >= 40) return 'Orta'
  return 'Düşük'
}

export default function ProductivityGauge({ score, size = 'md' }: ProductivityGaugeProps) {
  const color = getScoreColor(score)
  const label = getScoreLabel(score)
  const data = [
    { value: score },
    { value: 100 - score },
  ]

  const sizeMap = { sm: 80, md: 120, lg: 160 }
  const height = sizeMap[size]

  return (
    <div className="flex flex-col items-center">
      <div style={{ height }} className="w-full">
        <ResponsiveContainer width="100%" height="100%">
          <PieChart>
            <Pie
              data={data}
              cx="50%"
              cy="100%"
              startAngle={180}
              endAngle={0}
              innerRadius="60%"
              outerRadius="80%"
              dataKey="value"
              strokeWidth={0}
            >
              <Cell fill={color} />
              <Cell fill="#1e293b" />
            </Pie>
          </PieChart>
        </ResponsiveContainer>
      </div>
      <div className="-mt-4 text-center">
        <p className="text-2xl font-bold" style={{ color }}>
          {Math.round(score)}
        </p>
        <p className="text-xs text-slate-400">{label} Verimlilik</p>
      </div>
    </div>
  )
}
