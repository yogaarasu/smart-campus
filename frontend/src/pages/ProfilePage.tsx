import { FormEvent, useState } from 'react'
import { changePassword } from '../api/auth'
import { uploadSignature } from '../api/people'
import { useAuth } from '../context/AuthContext'
import { useAction } from '../hooks/useAction'
import { Field, PageHeader, TextInput } from '../components/ui'
import { label } from '../utils/format'

export default function ProfilePage() {
  const { user } = useAuth()
  const { busy, run } = useAction()
  const [f, setF] = useState({ currentPassword: '', newPassword: '' })
  const save = async (e: FormEvent) => { e.preventDefault(); if (await run(() => changePassword(f.currentPassword, f.newPassword), 'Password changed')) setF({ currentPassword: '', newPassword: '' }) }
  return (
    <>
      <PageHeader title="Profile and password" />
      <div className="panel max-w-md mb-5 text-sm"><p><strong>{user!.fullName}</strong></p><p className="text-slate-600">{user!.username} · {label(user!.role)}</p></div>
      <form onSubmit={save} className="panel max-w-md mb-5">
        <Field label="Current password"><TextInput type="password" value={f.currentPassword} onChange={(e) => setF({ ...f, currentPassword: e.target.value })} required autoComplete="current-password" /></Field>
        <Field label="New password (8+ characters, letters and numbers)"><TextInput type="password" value={f.newPassword} onChange={(e) => setF({ ...f, newPassword: e.target.value })} required minLength={8} autoComplete="new-password" /></Field>
        <button className="btn" disabled={busy}>Change password</button>
      </form>
      {user!.role === 'HOD' && (
        <div className="panel max-w-md"><h2 className="font-bold mb-2">Signature for ID cards</h2>
          <p className="text-sm text-slate-600 mb-3">Upload a clear PNG or JPG of your signature on a white background.</p>
          <input type="file" accept="image/png,image/jpeg" onChange={(e) => { const file = e.target.files?.[0]; if (file) run(() => uploadSignature(file), 'Signature saved') }} /></div>)}
    </>
  )
}
