import { ClassUpdate } from '../types'
import { Badge, Empty } from './ui'
import { updateInfo } from '../utils/updates'
import { fmtTime } from '../utils/format'

export function ClassUpdateFeed({ updates }: { updates: ClassUpdate[] }) {
  if (updates.length === 0) return <Empty text="No updates yet today." />
  return (
    <ul className="space-y-2">
      {[...updates].reverse().map((u) => {
        const info = updateInfo(u.type)
        return (
          <li key={u.id} className="panel">
            <div className="flex flex-wrap items-center gap-2">
              <Badge tone={info?.tone ?? 'info'}>{info?.label ?? u.type}</Badge>
              <span className="text-sm font-semibold">Hour {u.period}</span>
              <span className="text-xs text-slate-500 ml-auto">{fmtTime(u.createdAt)}</span>
            </div>
            <p className="text-sm mt-2">{info?.student}</p>
            {u.message && <p className="text-sm text-slate-600 mt-1">{u.staffName}: {u.message}</p>}
          </li>
        )
      })}
    </ul>
  )
}
