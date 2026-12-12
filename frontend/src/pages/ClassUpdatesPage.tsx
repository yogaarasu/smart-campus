import { useEffect, useState } from 'react'
import { postUpdate, todayUpdates } from '../api/classUpdates'
import { listStaff } from '../api/people'
import { useAuth } from '../context/AuthContext'
import { useAction } from '../hooks/useAction'
import { useAsync } from '../hooks/useAsync'
import { useClasses } from '../hooks/useClasses'
import { useClassSocket } from '../hooks/useClassSocket'
import { ClassPicker } from '../components/ClassPicker'
import { ClassUpdateFeed } from '../components/ClassUpdateFeed'
import { Field, PageHeader, Select, TextInput } from '../components/ui'
import { UPDATE_TYPES } from '../utils/updates'
import { ClassUpdate } from '../types'

export default function ClassUpdatesPage() {
  const { user } = useAuth()
  const admin = user!.role === 'HOD' || user!.role === 'TUTOR'
  const classes = useClasses()
  const [classId, setClassId] = useState('')
  const [period, setPeriod] = useState(1)
  const [message, setMessage] = useState('')
  const [sub, setSub] = useState('')
  const staff = useAsync(() => listStaff(user!.departmentId!), [], admin)
  const initial = useAsync(() => todayUpdates(classId), [classId], !!classId)
  const [updates, setUpdates] = useState<ClassUpdate[]>([])
  const { busy, run } = useAction()
  useEffect(() => { if (initial.data) setUpdates(initial.data) }, [initial.data])
  useClassSocket<ClassUpdate>(classId || undefined, (u) => setUpdates((x) => (x.some((y) => y.id === u.id) ? x : [...x, u])))

  const send = (type: string) => run(() => postUpdate({ classId, period, type, message: message || null, substituteStaffUserId: sub || null }), 'Students have been told')
  return (
    <>
      <PageHeader title="Post a class update" hint="Tell students whether to wait in the classroom or whether the hour is free. Staff-absent and cancelled hours never count as absences." />
      <div className="grid sm:grid-cols-3 gap-3 mb-4">
        <ClassPicker classes={classes.data ?? []} value={classId} onChange={setClassId} />
        <Field label="Hour"><Select value={period} onChange={(e) => setPeriod(+e.target.value)}>{[1, 2, 3, 4, 5].map((p) => <option key={p} value={p}>Hour {p}</option>)}</Select></Field>
        <Field label="Message (optional)"><TextInput value={message} maxLength={300} onChange={(e) => setMessage(e.target.value)} placeholder="For example: back in 10 minutes" /></Field>
      </div>
      {admin && <Field label="Substitute staff (only for 'Substitute staff assigned')"><Select value={sub} onChange={(e) => setSub(e.target.value)}><option value="">None</option>{(staff.data ?? []).filter((s) => s.role !== 'HOD').map((s) => <option key={s.userId} value={s.userId}>{s.name}</option>)}</Select></Field>}
      <div className="grid sm:grid-cols-2 lg:grid-cols-3 gap-2 mb-6">
        {UPDATE_TYPES.filter((u) => admin || u.type !== 'SUBSTITUTE_ASSIGNED').map((u) => (
          <button key={u.type} className="btn-ghost justify-start" disabled={busy || !classId} onClick={() => send(u.type)}>{u.label}</button>))}
      </div>
      <h2 className="font-bold mb-2">Today</h2>
      <ClassUpdateFeed updates={updates} />
    </>
  )
}
