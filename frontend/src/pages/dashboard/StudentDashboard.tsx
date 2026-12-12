import { Link } from 'react-router-dom'
import { myStudent } from '../../api/people'
import { nowNext } from '../../api/timetable'
import { studentSummary } from '../../api/attendance'
import { useAsync } from '../../hooks/useAsync'
import { Badge, Loading, PageHeader, Stat } from '../../components/ui'
import { thisMonth } from '../../utils/format'
import { Slot } from '../../types'

const SlotCard = ({ title, slot, tone }: { title: string; slot?: Slot; tone: 'now' | 'info' }) => (
  <div className={`panel ${tone === 'now' ? 'border-l-4 border-l-marker' : ''}`}>
    <Badge tone={tone}>{title}</Badge>
    {slot ? (<><p className="font-bold mt-2">{slot.subjectName}</p><p className="text-sm text-slate-600">{slot.staffName} · {slot.startTime.slice(0, 5)}–{slot.endTime.slice(0, 5)}</p></>)
      : <p className="text-sm text-slate-600 mt-2">Nothing scheduled</p>}
  </div>
)

export default function StudentDashboard() {
  const me = useAsync(myStudent, [])
  const nn = useAsync(() => nowNext(me.data!.classId), [me.data?.classId], !!me.data)
  const month = thisMonth()
  const att = useAsync(() => studentSummary(me.data!.id, `${month}-01`, new Date().toISOString().slice(0, 10)), [me.data?.id], !!me.data)
  if (me.loading) return <Loading />
  return (
    <>
      <PageHeader title={`Hello, ${me.data?.name ?? ''}`} hint="What is on right now and what comes next." actions={<Link className="btn" to="/live">Live class status</Link>} />
      <div className="grid md:grid-cols-3 gap-3">
        <SlotCard title="Now" slot={nn.data?.current} tone="now" />
        <SlotCard title="Next hour" slot={nn.data?.next} tone="info" />
        <Stat label="Attendance this month" value={att.data ? `${att.data.percentage}%` : '-'} sub={att.data ? `${att.data.attended} of ${att.data.total} hours` : undefined} />
      </div>
    </>
  )
}
