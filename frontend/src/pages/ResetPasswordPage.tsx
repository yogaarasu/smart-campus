import { FormEvent, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { resetPassword } from '../api/passwordReset'
import { errorMessage } from '../api/client'
import { useToast } from '../context/ToastContext'
import { Field, TextInput } from '../components/ui'

export default function ResetPasswordPage() {
  const nav = useNavigate()
  const toast = useToast()
  const [f, setF] = useState({ username: '', code: '', newPassword: '', confirm: '' })
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const set = (k: keyof typeof f) => (e: { target: { value: string } }) => setF({ ...f, [k]: e.target.value })

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    if (f.newPassword !== f.confirm) { setError('The two passwords do not match'); return }
    setBusy(true); setError('')
    try { await resetPassword(f.username.trim(), f.code, f.newPassword); toast.success('Password changed. Please sign in.'); nav('/login') }
    catch (err) { setError(errorMessage(err)) }
    finally { setBusy(false) }
  }

  return (
    <div className="min-h-screen flex items-center justify-center p-6">
      <form onSubmit={submit} className="w-full max-w-sm">
        <h1 className="text-xl font-bold mb-1">Set a new password</h1>
        <p className="text-sm text-slate-600 mb-5">Enter the one-time code your tutor or HOD gave you. It works once and expires in 30 minutes.</p>
        <Field label="Username or registration number"><TextInput value={f.username} onChange={set('username')} required autoComplete="username" /></Field>
        <Field label="One-time code"><TextInput value={f.code} onChange={set('code')} required placeholder="ABCD-2345" autoComplete="one-time-code" /></Field>
        <Field label="New password (8+ characters, letters and numbers)"><TextInput type="password" value={f.newPassword} onChange={set('newPassword')} required minLength={8} autoComplete="new-password" /></Field>
        <Field label="Confirm new password"><TextInput type="password" value={f.confirm} onChange={set('confirm')} required minLength={8} autoComplete="new-password" /></Field>
        {error && <p className="text-sm text-alarm mb-3" role="alert">{error}</p>}
        <button className="btn w-full" disabled={busy}>{busy ? 'Saving...' : 'Change password'}</button>
        <p className="text-sm mt-5"><Link className="underline" to="/login">Back to sign in</Link></p>
      </form>
    </div>
  )
}
