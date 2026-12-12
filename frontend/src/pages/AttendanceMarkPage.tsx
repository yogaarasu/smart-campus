import { useEffect, useState } from 'react'
import { markAttendance, periodRecords } from '../api/attendance'
import { listStudents } from '../api/people'
import { useAction } from '../hooks/useAction'
import { useAsync } from '../hooks/useAsync'
import { useClasses } from '../hooks/useClasses'
import { ClassPicker } from '../components/ClassPicker'
import { ConfirmDialog } from '../components/Modal'
import { ErrorNote, Field, Loading, PageHeader, Select, TextInput } from '../components/ui'
import { today } from '../utils/format'
import { AttendanceStatus } from '../types'

const STATUSES: { v: AttendanceStatus; l: string }[] = [{ v: 'PRESENT', l: 'Present' }, { v: 'ABSENT', l: 'Absent' }, { v: 'LATE', l: 'Late' }, { v: 'ON_DUTY', l: 'On duty' }]

export default function AttendanceMarkPage() {
  const classes = useClasses()
  const [classId, setClassId] = useState('')
  const [date, setDate] = useState(today())
  const [period, setPeriod] = useState(1)
  const [status, setStatus] = useState<Record<string, AttendanceStatus>>({})
  const [confirm, setConfirm] = useState(false)
  const roster = useAsync(() => listStudents({ classId, size: 100 }), [classId], !!classId)
  const existing = useAsync(() => periodRecords(classId, date, period), [classId, date, period], !!classId)
  const { busy, run } = useAction()

  useEffect(() => {
    const m: Record<string, AttendanceStatus> = {}
    ;(roster.data?.content ?? []).forEach((s) => { m[s.id] = 'PRESENT' })
    ;(existing.data ?? []).forEach((r) => { m[r.studentId] = r.status })
    setStatus(m)
  }, [roster.data, existing.data])

  const submit = async () => {
    setConfirm(false)
    const entries = Object.entries(status).map(([studentId, st]) => ({ studentId, status: st }))
    if (await run(() => markAttendance({ classId, date, period, entries }), `Hour ${period} attendance saved`)) existing.reload()
  }
  const students = roster.data?.content ?? []
  const absent = Object.values(status).filter((s) => s === 'ABSENT').length

  return (
    <>
      <PageHeader title="Mark attendance" hint="You can mark only the classes and hours your tutor or HOD has authorized." />
      <div className="grid sm:grid-cols-3 gap-3 mb-4">
        <ClassPicker classes={classes.data ?? []} value={classId} onChange={setClassId} />
        <Field label="Date"><TextInput type="date" max={today()} value={date} onChange={(e) => setDate(e.target.value)} /></Field>
        <Field label="Hour"><Select value={period} onChange={(e) => setPeriod(+e.target.value)}>{[1, 2, 3, 4, 5].map((p) => <option key={p} value={p}>Hour {p}</option>)}</Select></Field>
      </div>
      <ErrorNote text={existing.error} />
      {roster.loading || existing.loading ? <Loading /> : !existing.error && (
        <>
          <div className="flex flex-wrap gap-2 mb-3">
            <button className="btn-ghost" onClick={() => setStatus(Object.fromEntries(students.map((s) => [s.id, 'PRESENT' as AttendanceStatus])))}>Mark everyone present</button>
            <span className="text-sm self-center text-slate-600">{students.length} students · {absent} absent</span>
          </div>
          <div className="bg-white border border-slate-200 rounded divide-y">
            {students.map((s) => (
              <div key={s.id} className="flex flex-wrap items-center gap-3 px-3 py-2">
                <span className="w-28 text-sm text-slate-600">{s.registrationNumber}</span><span className="flex-1 min-w-[8rem] text-sm font-semibold">{s.name}</span>
                <div className="flex gap-1" role="radiogroup" aria-label={`Status for ${s.name}`}>
                  {STATUSES.map((o) => (
                    <button key={o.v} role="radio" aria-checked={status[s.id] === o.v} onClick={() => setStatus({ ...status, [s.id]: o.v })}
                      className={`px-2.5 py-1 rounded text-xs font-semibold border ${status[s.id] === o.v ? (o.v === 'ABSENT' ? 'bg-alarm text-white border-alarm' : 'bg-teal text-white border-teal') : 'bg-white border-slate-300'}`}>{o.l}</button>))}
                </div>
              </div>))}
          </div>
          <div className="mt-4"><button className="btn" disabled={busy || students.length === 0} onClick={() => setConfirm(true)}>Save hour {period}</button></div>
        </>
      )}
      {confirm && <ConfirmDialog title={`Save hour ${period} attendance?`} text={`${absent} of ${students.length} students are marked absent.`} confirmLabel="Save attendance" onCancel={() => setConfirm(false)} onConfirm={submit} />}
    </>
  )
}
