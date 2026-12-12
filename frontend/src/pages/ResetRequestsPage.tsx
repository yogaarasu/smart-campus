import { FormEvent, useState } from 'react'
import { decideReset, issueResetCode, pendingResets, ResetCode, ResetView } from '../api/passwordReset'
import { useAction } from '../hooks/useAction'
import { useAsync } from '../hooks/useAsync'
import { useToast } from '../context/ToastContext'
import { Modal } from '../components/Modal'
import { Column, Field, Loading, PageHeader, Table, TextInput } from '../components/ui'
import { fmtDate, label } from '../utils/format'

/** Approver screen: tutor (own students), HOD (department), principal (HODs). */
export default function ResetRequestsPage() {
  const { data, loading, reload } = useAsync(pendingResets, [])
  const { busy, run } = useAction()
  const toast = useToast()
  const [code, setCode] = useState<ResetCode | null>(null)
  const [username, setUsername] = useState('')

  const approve = async (r: ResetView) => { let out: ResetCode | undefined; if (await run(async () => { out = await decideReset(r.id, true) }, 'Approved')) { setCode(out!); reload() } }
  const reject = async (r: ResetView) => { if (await run(() => decideReset(r.id, false), 'Request rejected')) reload() }
  const issue = async (e: FormEvent) => { e.preventDefault(); let out: ResetCode | undefined; if (await run(async () => { out = await issueResetCode(username.trim()) }, 'Code created')) { setCode(out!); setUsername(''); reload() } }
  const copy = () => navigator.clipboard.writeText(code!.code).then(() => toast.success('Code copied'))

  const cols: Column<ResetView>[] = [
    { head: 'Name', cell: (r) => r.fullName }, { head: 'Username', cell: (r) => r.username }, { head: 'Role', cell: (r) => label(r.role) }, { head: 'Requested', cell: (r) => fmtDate(r.createdAt) },
    { head: '', cell: (r) => <div className="flex gap-1"><button className="btn" disabled={busy} onClick={() => approve(r)}>Approve</button><button className="btn-ghost" disabled={busy} onClick={() => reject(r)}>Reject</button></div> },
  ]
  return (
    <>
      <PageHeader title="Password reset requests" hint="Approve only after you are sure the person is who they say they are. You will get a one-time code to give them in person or by phone." />
      {loading ? <Loading /> : <Table rows={data ?? []} cols={cols} empty="No pending requests." />}
      <form onSubmit={issue} className="panel max-w-md mt-6">
        <h2 className="font-bold mb-1">Create a code without a request</h2>
        <p className="text-sm text-slate-600 mb-3">For someone who cannot use the Forgot password page, for example a student with no date of birth on file.</p>
        <Field label="Username or registration number"><TextInput value={username} onChange={(e) => setUsername(e.target.value)} required /></Field>
        <button className="btn" disabled={busy}>Create one-time code</button>
      </form>
      {code && (
        <Modal title="One-time code" onClose={() => setCode(null)}>
          <p className="text-sm mb-2">Give this code to <strong>{code.username}</strong>. It is shown only now, works once, and expires in {code.validMinutes} minutes.</p>
          <p className="text-3xl font-bold tracking-widest text-center py-4 bg-chalk rounded my-3" aria-live="polite">{code.code}</p>
          <p className="text-xs text-slate-600 mb-4">They enter it at the Forgot password link on the sign-in page, then choose a new password.</p>
          <div className="flex gap-2"><button className="btn" onClick={copy}>Copy code</button><button className="btn-ghost" onClick={() => setCode(null)}>Done</button></div>
        </Modal>
      )}
    </>
  )
}
