import { FormEvent, useState } from 'react'
import { applyLeave, decideLeave, listLeaves } from '../api/misc'
import { useAuth } from '../context/AuthContext'
import { useAction } from '../hooks/useAction'
import { useAsync } from '../hooks/useAsync'
import { Badge, Column, Field, Loading, PageHeader, Table, TextInput } from '../components/ui'
import { label, today } from '../utils/format'
import { Leave } from '../types'

export default function LeavesPage() {
  const { user } = useAuth()
  const { data, loading, reload } = useAsync(listLeaves, [])
  const { busy, run } = useAction()
  const [f, setF] = useState({ fromDate: today(), toDate: today(), reason: '' })
  const canApply = user!.role !== 'PRINCIPAL'
  const canDecide = user!.role !== 'STUDENT' && user!.role !== 'SUBJECT_STAFF'
  const submit = async (e: FormEvent) => { e.preventDefault(); if (await run(() => applyLeave(f), 'Leave request sent')) { setF({ ...f, reason: '' }); reload() } }
  const cols: Column<Leave>[] = [
    { head: 'Name', cell: (l) => l.requesterName }, { head: 'Role', cell: (l) => label(l.requesterRole) }, { head: 'Dates', cell: (l) => `${l.fromDate} to ${l.toDate}` }, { head: 'Reason', cell: (l) => l.reason },
    { head: 'Status', cell: (l) => <Badge tone={l.status === 'APPROVED' ? 'ok' : l.status === 'REJECTED' ? 'bad' : 'warn'}>{label(l.status)}</Badge> },
    { head: '', cell: (l) => canDecide && l.status === 'PENDING' && l.requesterName !== user!.fullName
      ? <div className="flex gap-1"><button className="btn" disabled={busy} onClick={() => run(() => decideLeave(l.id, true), 'Leave approved').then(reload)}>Approve</button>
        <button className="btn-ghost" disabled={busy} onClick={() => run(() => decideLeave(l.id, false), 'Leave rejected').then(reload)}>Reject</button></div> : null },
  ]
  return (
    <>
      <PageHeader title="Leave" hint="Student leave goes to the class tutor, staff leave to the HOD, and HOD leave to the principal." />
      {canApply && (
        <form onSubmit={submit} className="panel grid sm:grid-cols-3 gap-3 mb-5">
          <Field label="From"><TextInput type="date" value={f.fromDate} onChange={(e) => setF({ ...f, fromDate: e.target.value })} required /></Field>
          <Field label="To"><TextInput type="date" value={f.toDate} min={f.fromDate} onChange={(e) => setF({ ...f, toDate: e.target.value })} required /></Field>
          <Field label="Reason"><TextInput value={f.reason} onChange={(e) => setF({ ...f, reason: e.target.value })} required maxLength={500} /></Field>
          <div className="sm:col-span-3"><button className="btn" disabled={busy}>Apply for leave</button></div>
        </form>)}
      {loading ? <Loading /> : <Table rows={data ?? []} cols={cols} empty="No leave requests." />}
    </>
  )
}
