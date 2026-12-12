import { FormEvent, useState } from 'react'
import { Link } from 'react-router-dom'
import { forgotPassword } from '../api/passwordReset'
import { errorMessage } from '../api/client'
import { Field, TextInput } from '../components/ui'

export default function ForgotPasswordPage() {
  const [username, setUsername] = useState('')
  const [identifier, setIdentifier] = useState('')
  const [done, setDone] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setBusy(true); setError('')
    try { setDone((await forgotPassword(username.trim(), identifier.trim())).message) }
    catch (err) { setError(errorMessage(err)) }
    finally { setBusy(false) }
  }

  return (
    <div className="min-h-screen flex items-center justify-center p-6">
      <div className="w-full max-w-sm">
        <h1 className="text-xl font-bold mb-1">Forgot password</h1>
        <p className="text-sm text-slate-600 mb-5">Your request goes to your class tutor or HOD (HODs to the principal). They will give you a one-time code.</p>
        {done ? (
          <div className="panel text-sm">
            <p className="mb-3">{done}</p>
            <p className="mb-4">Once your approver gives you the code, use it on the next page.</p>
            <Link className="btn" to="/reset-password">I have a code</Link>
          </div>
        ) : (
          <form onSubmit={submit}>
            <Field label="Username or registration number"><TextInput value={username} onChange={(e) => setUsername(e.target.value)} required autoComplete="username" /></Field>
            <Field label="Verification">
              <TextInput value={identifier} onChange={(e) => setIdentifier(e.target.value)} required placeholder="Employee ID, or date of birth / phone" />
            </Field>
            <p className="text-xs text-slate-500 -mt-2 mb-4">Staff: employee ID. Students: date of birth as yyyy-mm-dd, or the phone number registered with the college.</p>
            {error && <p className="text-sm text-alarm mb-3" role="alert">{error}</p>}
            <button className="btn w-full" disabled={busy}>{busy ? 'Sending...' : 'Send request'}</button>
          </form>
        )}
        <p className="text-sm mt-5"><Link className="underline" to="/login">Back to sign in</Link></p>
      </div>
    </div>
  )
}
