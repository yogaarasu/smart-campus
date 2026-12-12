import { FormEvent, useState } from 'react'
import { createAnnouncement, listAnnouncements } from '../api/misc'
import { listDepartments } from '../api/org'
import { useAuth } from '../context/AuthContext'
import { useAction } from '../hooks/useAction'
import { useAsync } from '../hooks/useAsync'
import { useClasses } from '../hooks/useClasses'
import { Modal } from '../components/Modal'
import { Badge, Empty, Field, Loading, PageHeader, Select, TextInput } from '../components/ui'
import { fmtDate, label } from '../utils/format'

export default function AnnouncementsPage() {
  const { user } = useAuth()
  const canPost = ['PRINCIPAL', 'HOD', 'TUTOR'].includes(user!.role)
  const { data, loading, reload } = useAsync(listAnnouncements, [])
  const depts = useAsync(listDepartments, [], canPost && user!.role === 'PRINCIPAL')
  const classes = useClasses(user!.role === 'PRINCIPAL' ? undefined : undefined)
  const { busy, run } = useAction()
  const scopes = user!.role === 'PRINCIPAL' ? ['COLLEGE', 'DEPARTMENT'] : user!.role === 'HOD' ? ['DEPARTMENT', 'CLASS'] : ['CLASS']
  const [open, setOpen] = useState(false)
  const [f, setF] = useState({ scope: scopes[0], scopeId: '', title: '', body: '' })

  const save = async (e: FormEvent) => {
    e.preventDefault()
    if (await run(() => createAnnouncement({ ...f, scopeId: f.scope === 'DEPARTMENT' && user!.role === 'HOD' ? user!.departmentId : f.scopeId || null }), 'Announcement posted')) { setOpen(false); reload() }
  }
  return (
    <>
      <PageHeader title="Announcements" actions={canPost && <button className="btn" onClick={() => setOpen(true)}>New announcement</button>} />
      {loading ? <Loading /> : (data ?? []).length === 0 ? <Empty text="No announcements yet." /> : (
        <ul className="space-y-3">{(data ?? []).map((a) => (
          <li key={a.id} className="panel"><div className="flex items-center gap-2"><Badge tone="info">{label(a.scope)}</Badge><span className="text-xs text-slate-500">{a.createdByName} · {fmtDate(a.createdAt)}</span></div>
            <h2 className="font-bold mt-2">{a.title}</h2><p className="text-sm whitespace-pre-wrap mt-1">{a.body}</p></li>))}</ul>)}
      {open && (
        <Modal title="New announcement" onClose={() => setOpen(false)}>
          <form onSubmit={save}>
            <Field label="Audience"><Select value={f.scope} onChange={(e) => setF({ ...f, scope: e.target.value, scopeId: '' })}>{scopes.map((s) => <option key={s} value={s}>{label(s)}</option>)}</Select></Field>
            {f.scope === 'DEPARTMENT' && user!.role === 'PRINCIPAL' && <Field label="Department"><Select value={f.scopeId} onChange={(e) => setF({ ...f, scopeId: e.target.value })} required><option value="">Choose</option>{(depts.data ?? []).map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}</Select></Field>}
            {f.scope === 'CLASS' && <Field label="Class"><Select value={f.scopeId} onChange={(e) => setF({ ...f, scopeId: e.target.value })} required><option value="">Choose</option>{(classes.data ?? []).map((c) => <option key={c.id} value={c.id}>{c.displayName}</option>)}</Select></Field>}
            <Field label="Title"><TextInput value={f.title} onChange={(e) => setF({ ...f, title: e.target.value })} required maxLength={150} /></Field>
            <Field label="Message"><textarea className="input min-h-[120px]" value={f.body} onChange={(e) => setF({ ...f, body: e.target.value })} required maxLength={3000} /></Field>
            <button className="btn" disabled={busy}>Post announcement</button>
          </form>
        </Modal>
      )}
    </>
  )
}
