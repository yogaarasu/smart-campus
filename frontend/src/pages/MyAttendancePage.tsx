import { useState } from 'react'
import { myStudent } from '../api/people'
import { studentRecords, studentSummary } from '../api/attendance'
import { useAsync } from '../hooks/useAsync'
import { Badge, Field, Loading, PageHeader, Stat, Table, TextInput } from '../components/ui'
import { label, thisMonth } from '../utils/format'

export default function MyAttendancePage() {
  const me = useAsync(myStudent, [])
  const [month, setMonth] = useState(thisMonth())
  const from = `${month}-01`
  const to = new Date(+month.slice(0, 4), +month.slice(5, 7), 0).toLocaleDateString('en-CA')
  const sum = useAsync(() => studentSummary(me.data!.id, from, to), [me.data?.id, month], !!me.data)
  const recs = useAsync(() => studentRecords(me.data!.id, from, to), [me.data?.id, month], !!me.data)
  if (me.loading) return <Loading />
  const pct = sum.data?.percentage ?? 0
  return (
    <>
      <PageHeader title="My attendance" hint="Hours where staff were absent or the class was cancelled are not counted against you." />
      <div className="max-w-xs mb-4"><Field label="Month"><TextInput type="month" value={month} onChange={(e) => setMonth(e.target.value)} /></Field></div>
      <div className="grid sm:grid-cols-3 gap-3 mb-5">
        <Stat label="Attendance" value={`${pct}%`} sub={pct < 75 && (sum.data?.total ?? 0) > 0 ? 'Below the 75% requirement' : undefined} />
        <Stat label="Hours attended" value={sum.data?.attended ?? 0} /><Stat label="Hours counted" value={sum.data?.total ?? 0} />
      </div>
      <Table rows={[...(recs.data ?? [])].sort((a, b) => b.date.localeCompare(a.date) || a.period - b.period)} empty="No attendance recorded for this month."
        cols={[{ head: 'Date', cell: (r) => r.date }, { head: 'Hour', cell: (r) => r.period }, { head: 'Status', cell: (r) => <Badge tone={r.status === 'ABSENT' ? 'bad' : 'ok'}>{label(r.status)}</Badge> }]} />
    </>
  )
}
