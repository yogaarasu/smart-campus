import { useEffect, useState } from 'react'
import { myStudent } from '../api/people'
import { nowNext } from '../api/timetable'
import { todayUpdates } from '../api/classUpdates'
import { useAsync } from '../hooks/useAsync'
import { useClassSocket } from '../hooks/useClassSocket'
import { ClassUpdateFeed } from '../components/ClassUpdateFeed'
import { Badge, Loading, PageHeader } from '../components/ui'
import { updateInfo } from '../utils/updates'
import { ClassUpdate } from '../types'

/** Student view: current and next hour, with staff updates arriving live over WebSocket. */
export default function LiveClassPage() {
  const me = useAsync(myStudent, [])
  const classId = me.data?.classId
  const nn = useAsync(() => nowNext(classId!), [classId], !!classId)
  const initial = useAsync(() => todayUpdates(classId!), [classId], !!classId)
  const [updates, setUpdates] = useState<ClassUpdate[]>([])
  useEffect(() => { if (initial.data) setUpdates(initial.data) }, [initial.data])
  useClassSocket<ClassUpdate>(classId, (u) => { setUpdates((x) => [...x, u]); nn.reload() })

  if (me.loading || nn.loading) return <Loading />
  const latestFor = (p?: number) => [...updates].reverse().find((u) => u.period === p)
  const cur = nn.data?.current, next = nn.data?.next
  const curUpdate = latestFor(cur?.period), nextUpdate = latestFor(next?.period)

  return (
    <>
      <PageHeader title="Live class status" hint="Updates from your staff appear here the moment they are posted." />
      <div className="grid md:grid-cols-2 gap-3 mb-6">
        <div className="panel border-l-4 border-l-marker">
          <Badge tone="now">Now</Badge>
          {cur ? (<><p className="text-lg font-bold mt-2">{cur.subjectName}</p><p className="text-sm text-slate-600">{cur.staffName} · Hour {cur.period}</p>
            <p className="text-sm mt-3 font-semibold">{curUpdate ? updateInfo(curUpdate.type)?.student : 'No update from staff yet.'}</p></>) : <p className="text-sm text-slate-600 mt-2">No class is running right now.</p>}
        </div>
        <div className="panel">
          <Badge tone="info">Next hour</Badge>
          {next ? (<><p className="text-lg font-bold mt-2">{next.subjectName}</p><p className="text-sm text-slate-600">{next.staffName} · {next.startTime.slice(0, 5)}</p>
            <p className="text-sm mt-3 font-semibold">{nextUpdate ? updateInfo(nextUpdate.type)?.student : 'Class as scheduled.'}</p></>) : <p className="text-sm text-slate-600 mt-2">No more classes today.</p>}
        </div>
      </div>
      <h2 className="font-bold mb-2">Today's updates</h2>
      <ClassUpdateFeed updates={updates} />
    </>
  )
}
