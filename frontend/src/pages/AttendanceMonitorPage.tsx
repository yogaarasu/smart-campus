import { useState } from 'react'
import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { correctRecord, dayOverview, monthly, periodRecords } from '../api/attendance'
import { listStudents } from '../api/people'
import { openFile } from '../api/client'
import { useAction } from '../hooks/useAction'
import { useAsync } from '../hooks/useAsync'
import { useClasses } from '../hooks/useClasses'
import { ClassPicker } from '../components/ClassPicker'
import { Badge, Field, Loading, PageHeader, Select, Table, TextInput } from '../components/ui'
import { label, thisMonth, today } from '../utils/format'
import { useToast } from '../context/ToastContext'
import { AttendanceStatus } from '../types'

const TONE: Record<string, 'ok' | 'warn' | 'bad' | 'info'> = { SUBMITTED: 'ok', PENDING: 'warn', STAFF_ABSENT: 'bad', CLASS_CANCELLED: 'bad', FREE_HOUR: 'info', NO_CLASS: 'info' }

export default function AttendanceMonitorPage() {
  const classes = useClasses()
  const [classId, setClassId] = useState('')
  const [date, setDate] = useState(today())
  const [month, setMonth] = useState(thisMonth())
  const [period, setPeriod] = useState(1)
  const [reason, setReason] = useState('')
  const day = useAsync(() => dayOverview(classId, date), [classId, date], !!classId)
  const report = useAsync(() => monthly(classId, month), [classId, month], !!classId)
  const recs = useAsync(() => periodRecords(classId, date, period), [classId, date, period], !!classId)
  const roster = useAsync(() => listStudents({ classId, size: 100 }), [classId], !!classId)
  const { busy, run } = useAction()
  const toast = useToast()
  const name = (id: string) => roster.data?.content.find((s) => s.id === id)

  const correct = async (id: string, status: AttendanceStatus) => {
    if (!reason.trim()) { toast.error('Enter a reason for the correction first'); return }
    if (await run(() => correctRecord(id, { status, reason }), 'Correction saved and logged')) { recs.reload(); report.reload() }
  }

  return (
    <>
      <PageHeader title="Attendance monitor" hint="All five hours at a glance, monthly percentages and audited corrections."
        actions={<><button className="btn-ghost" disabled={!classId} onClick={() => openFile('/export/attendance.xlsx', { classId, month }, 'attendance.xlsx')}>Excel</button>
          <button className="btn-ghost" disabled={!classId} onClick={() => openFile('/export/attendance.pdf', { classId, month }, 'attendance.pdf')}>PDF</button></>} />
      <div className="grid sm:grid-cols-3 gap-3 mb-4">
        <ClassPicker classes={classes.data ?? []} value={classId} onChange={setClassId} />
        <Field label="Day"><TextInput type="date" value={date} onChange={(e) => setDate(e.target.value)} /></Field>
        <Field label="Month"><TextInput type="month" value={month} onChange={(e) => setMonth(e.target.value)} /></Field>
      </div>

      {day.loading ? <Loading /> : (
        <div className="grid grid-cols-2 md:grid-cols-5 gap-3 mb-6">
          {(day.data ?? []).map((p) => (
            <div key={p.period} className="panel">
              <p className="font-bold">Hour {p.period}</p>
              <p className="text-xs text-slate-600 min-h-[2rem]">{p.subjectName ?? 'No class'}<br />{p.staffName}</p>
              <Badge tone={TONE[p.state]}>{label(p.state)}</Badge>
              {p.state === 'SUBMITTED' && <p className="text-xs mt-1">{p.marked}/{p.total} marked</p>}
              {p.note && <p className="text-xs text-slate-500 mt-1">{p.note}</p>}
            </div>))}
        </div>
      )}

      <h2 className="font-bold mb-2">Monthly attendance</h2>
      <div className="panel h-64 mb-3"><ResponsiveContainer><BarChart data={report.data ?? []}><CartesianGrid strokeDasharray="3 3" /><XAxis dataKey="registrationNumber" hide /><YAxis domain={[0, 100]} /><Tooltip /><Bar dataKey="percentage" name="Attendance %" fill="#0F8B8D" /></BarChart></ResponsiveContainer></div>
      <Table rows={report.data ?? []} empty="No attendance recorded this month."
        cols={[{ head: 'Reg. no', cell: (s) => s.registrationNumber }, { head: 'Name', cell: (s) => s.name }, { head: 'Attended', cell: (s) => `${s.attended}/${s.total}` },
          { head: 'Percentage', cell: (s) => <Badge tone={s.total === 0 ? 'info' : s.percentage >= 75 ? 'ok' : 'bad'}>{s.percentage}%</Badge> }]} />

      <h2 className="font-bold mt-8 mb-2">Correct an entry</h2>
      <div className="grid sm:grid-cols-2 gap-3 mb-3">
        <Field label="Hour"><Select value={period} onChange={(e) => setPeriod(+e.target.value)}>{[1, 2, 3, 4, 5].map((p) => <option key={p} value={p}>Hour {p}</option>)}</Select></Field>
        <Field label="Reason for correction (kept in the audit history)"><TextInput value={reason} onChange={(e) => setReason(e.target.value)} maxLength={300} /></Field>
      </div>
      <Table rows={recs.data ?? []} empty="Nothing recorded for this hour."
        cols={[{ head: 'Student', cell: (r) => name(r.studentId)?.name ?? r.studentId }, { head: 'Status', cell: (r) => label(r.status) },
          { head: 'Change to', cell: (r) => <Select disabled={busy} value={r.status} onChange={(e) => correct(r.id, e.target.value as AttendanceStatus)}>{['PRESENT', 'ABSENT', 'LATE', 'ON_DUTY'].map((s) => <option key={s} value={s}>{label(s)}</option>)}</Select> },
          { head: 'Changes', cell: (r) => r.history.length }]} />
    </>
  )
}
