import { FormEvent, useState } from 'react'
import { decidePass, listPasses, requestPass } from '../api/misc'
import { useAuth } from '../context/AuthContext'
import { useAction } from '../hooks/useAction'
import { useAsync } from '../hooks/useAsync'
import { Modal } from '../components/Modal'
import { PdfPreview } from '../components/PdfPreview'
import { Badge, Column, Field, Loading, PageHeader, Table, TextInput } from '../components/ui'
import { label } from '../utils/format'
import { BusPass } from '../types'

export default function BusPassPage() {
  const { user } = useAuth()
  const student = user!.role === 'STUDENT'
  const { data, loading, reload } = useAsync(listPasses, [])
  const { busy, run } = useAction()
  const [f, setF] = useState({ fromLocation: '', toLocation: '', route: '' })
  const [view, setView] = useState<BusPass | null>(null)
  const [till, setTill] = useState('')

  const submit = async (e: FormEvent) => { e.preventDefault(); if (await run(() => requestPass(f), 'Request sent for approval')) { setF({ fromLocation: '', toLocation: '', route: '' }); reload() } }
  const cols: Column<BusPass>[] = [
    { head: 'Route', cell: (p) => `${p.fromLocation} to ${p.toLocation} (${p.route})` },
    { head: 'Status', cell: (p) => <Badge tone={p.status === 'APPROVED' ? 'ok' : p.status === 'REJECTED' ? 'bad' : 'warn'}>{label(p.status)}</Badge> },
    { head: 'Valid till', cell: (p) => p.validTill ?? '-' }, { head: 'Pass no.', cell: (p) => p.passNumber ?? '-' },
    { head: '', cell: (p) => p.status === 'APPROVED' ? <button className="btn-ghost" onClick={() => setView(p)}>View pass</button>
      : !student && p.status === 'PENDING' ? <div className="flex gap-1 items-center"><TextInput type="date" value={till} onChange={(e) => setTill(e.target.value)} aria-label="Valid till" />
        <button className="btn" disabled={busy} onClick={() => run(() => decidePass(p.id, true, till), 'Pass approved').then(reload)}>Approve</button>
        <button className="btn-ghost" disabled={busy} onClick={() => run(() => decidePass(p.id, false), 'Request rejected').then(reload)}>Reject</button></div> : null },
  ]
  return (
    <>
      <PageHeader title="Bus pass" hint={student ? 'Request a pass; it is issued after approval.' : 'Approve or reject student requests. Leave the date empty for one month.'} />
      {student && (
        <form onSubmit={submit} className="panel grid sm:grid-cols-3 gap-3 mb-5">
          <Field label="From"><TextInput value={f.fromLocation} onChange={(e) => setF({ ...f, fromLocation: e.target.value })} required maxLength={80} /></Field>
          <Field label="To"><TextInput value={f.toLocation} onChange={(e) => setF({ ...f, toLocation: e.target.value })} required maxLength={80} /></Field>
          <Field label="Route details"><TextInput value={f.route} onChange={(e) => setF({ ...f, route: e.target.value })} required maxLength={200} /></Field>
          <div className="sm:col-span-3"><button className="btn" disabled={busy}>Request bus pass</button></div>
        </form>)}
      {loading ? <Loading /> : <Table rows={data ?? []} cols={cols} empty="No bus pass requests yet." />}
      {view && <Modal title={`Pass ${view.passNumber}`} onClose={() => setView(null)}><PdfPreview url={`/bus-passes/${view.id}/pdf`} filename="bus-pass.pdf" /></Modal>}
    </>
  )
}
