import { FormEvent, useState } from 'react'
import { classPermissions, grantPermission, revokePermission } from '../api/attendance'
import { listAssignments, listStaff } from '../api/people'
import { useAuth } from '../context/AuthContext'
import { useAction } from '../hooks/useAction'
import { useAsync } from '../hooks/useAsync'
import { useClasses } from '../hooks/useClasses'
import { ClassPicker } from '../components/ClassPicker'
import { ConfirmDialog } from '../components/Modal'
import { Badge, Field, PageHeader, Select, Table, TextInput } from '../components/ui'
import { Permission } from '../types'

export default function AttendancePermissionsPage() {
  const { user } = useAuth()
  const classes = useClasses()
  const [classId, setClassId] = useState('')
  const perms = useAsync(() => classPermissions(classId), [classId], !!classId)
  const assigns = useAsync(() => listAssignments(classId), [classId], !!classId)
  const staff = useAsync(() => listStaff(user!.departmentId!), [])
  const { busy, run } = useAction()
  const [f, setF] = useState({ staffUserId: '', period: 1, date: '' })
  const [revoke, setRevoke] = useState<Permission | null>(null)
  const nameOf = (id: string) => staff.data?.find((s) => s.userId === id)?.name ?? id
  const staffIds = Array.from(new Set((assigns.data ?? []).map((a) => a.staffUserId)))

  const grant = async (e: FormEvent) => { e.preventDefault(); if (await run(() => grantPermission({ classId, staffUserId: f.staffUserId, period: f.period, date: f.date || null }), 'Permission granted')) perms.reload() }
  return (
    <>
      <PageHeader title="Attendance permissions" hint="Choose which staff member may mark which hour. Leave the date empty for every week." />
      <form onSubmit={grant} className="panel grid sm:grid-cols-4 gap-3 items-end mb-5">
        <ClassPicker classes={classes.data ?? []} value={classId} onChange={setClassId} />
        <Field label="Staff"><Select value={f.staffUserId} onChange={(e) => setF({ ...f, staffUserId: e.target.value })} required><option value="">Choose</option>{staffIds.map((id) => <option key={id} value={id}>{nameOf(id)}</option>)}</Select></Field>
        <Field label="Hour"><Select value={f.period} onChange={(e) => setF({ ...f, period: +e.target.value })}>{[1, 2, 3, 4, 5].map((p) => <option key={p} value={p}>Hour {p}</option>)}</Select></Field>
        <Field label="Only on date (optional)"><TextInput type="date" value={f.date} onChange={(e) => setF({ ...f, date: e.target.value })} /></Field>
        <div className="sm:col-span-4"><button className="btn" disabled={busy || !classId}>Grant permission</button></div>
      </form>
      <Table rows={(perms.data ?? []).filter((p) => p.active)} empty="No active permissions for this class."
        cols={[{ head: 'Staff', cell: (p) => nameOf(p.staffUserId) }, { head: 'Hour', cell: (p) => p.period }, { head: 'Applies', cell: (p) => p.date ?? <Badge tone="info">Every week</Badge> },
          { head: '', cell: (p) => <button className="btn-ghost" onClick={() => setRevoke(p)}>Revoke</button> }]} />
      {revoke && <ConfirmDialog title="Revoke permission?" text={`${nameOf(revoke.staffUserId)} will no longer be able to mark hour ${revoke.period}.`} confirmLabel="Revoke"
        onCancel={() => setRevoke(null)} onConfirm={async () => { await run(() => revokePermission(revoke.id), 'Permission revoked'); setRevoke(null); perms.reload() }} />}
    </>
  )
}
