import { FormEvent, useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { errorMessage } from '../api/client'
import { Field, TextInput } from '../components/ui'

export default function LoginPage() {
  const { user, signIn } = useAuth()
  const nav = useNavigate()
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  if (user) return <Navigate to="/" replace />

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setBusy(true); setError('')
    try { await signIn(username.trim(), password); nav('/') }
    catch (err) { setError(errorMessage(err)) }
    finally { setBusy(false) }
  }

  return (
    <div className="min-h-screen grid md:grid-cols-2">
      <div className="bg-ink text-white p-8 md:p-14 flex flex-col justify-end">
        <h1 className="text-3xl md:text-4xl font-bold leading-tight">Smart Campus</h1>
        <p className="mt-3 text-slate-300 max-w-sm">Attendance by the hour, timetables, results and passes for every class in the college.</p>
      </div>
      <div className="flex items-center justify-center p-6">
        <form onSubmit={submit} className="w-full max-w-sm">
          <h2 className="text-xl font-bold mb-5">Sign in</h2>
          <Field label="Username or registration number"><TextInput value={username} onChange={(e) => setUsername(e.target.value)} autoComplete="username" required /></Field>
          <Field label="Password"><TextInput type="password" value={password} onChange={(e) => setPassword(e.target.value)} autoComplete="current-password" required /></Field>
          {error && <p className="text-sm text-alarm mb-3" role="alert">{error}</p>}
          <button className="btn w-full" disabled={busy}>{busy ? 'Signing in...' : 'Sign in'}</button>
          <p className="text-sm mt-4"><Link className="underline" to="/forgot-password">Forgot password?</Link> · <Link className="underline" to="/reset-password">I have a reset code</Link></p>
        </form>
      </div>
    </div>
  )
}
