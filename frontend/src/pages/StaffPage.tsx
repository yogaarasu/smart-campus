import { FormEvent, useState } from 'react'
import { createStaff, listStaff } from '../api/people'
import { useAuth } from '../context/AuthContext'
import { useAsync } from '../hooks/useAsync'
import { useAction } from '../hooks/useAction'
import { Column, ErrorNote, Field, Loading, PageHeader, Select, Table, TextInput } from '../components/ui'
import { Modal } from '../components/Modal'
import { Staff } from '../types'
import { label } from '../utils/format'

const blank = { fullName: '', username: '', email: '', employeeId: '', role: 'SUBJECT_STAFF', designation: '', phone: '', qualification: '', password: '' }

export default function StaffPage() {
  const { user } = useAuth()
  const { data, loading, error, reload } = useAsync(() => listStaff(user!.departmentId!), [])
  const { busy, run } = useAction()
  const [open, setOpen] = useState(false)
  const [f, setF] = useState(blank)
  const set = (k: keyof typeof blank) => (e: { target: { value: string } }) => setF({ ...f, [k]: e.target.value })

  const save = async (e: FormEvent) => {
    e.preventDefault()
    if (await run(() => createStaff({ ...f, departmentId: user!.departmentId }), 'Faculty account created')) { setOpen(false); setF(blank); reload() }
  }
  const cols: Column<Staff>[] = [
    { head: 'Employee ID', cell: (s) => s.employeeId }, { head: 'Name', cell: (s) => s.name },
    { head: 'Role', cell: (s) => label(s.role ?? '') }, { head: 'Designation', cell: (s) => s.designation ?? '-' }, { head: 'Phone', cell: (s) => s.phone ?? '-' },
  ]
  return (
    <>
      <PageHeader title="Faculty" hint="Tutors manage a class. Subject staff teach and mark attendance only where permitted." actions={<button className="btn" onClick={() => setOpen(true)}>Add faculty</button>} />
      <ErrorNote text={error} />
      {loading ? <Loading /> : <Table rows={data ?? []} cols={cols} empty="No faculty yet." />}
      {open && (
        <Modal title="Add faculty" onClose={() => setOpen(false)}>
          <form onSubmit={save}>
            <Field label="Full name"><TextInput value={f.fullName} onChange={set('fullName')} required /></Field>
            <Field label="Username"><TextInput value={f.username} onChange={set('username')} required pattern="[A-Za-z0-9._-]{3,40}" /></Field>
            <Field label="Employee ID"><TextInput value={f.employeeId} onChange={set('employeeId')} required /></Field>
            <Field label="Role"><Select value={f.role} onChange={set('role')}><option value="TUTOR">Class tutor</option><option value="SUBJECT_STAFF">Subject staff</option></Select></Field>
            <Field label="Email"><TextInput type="email" value={f.email} onChange={set('email')} /></Field>
            <Field label="Designation"><TextInput value={f.designation} onChange={set('designation')} /></Field>
            <Field label="Phone"><TextInput value={f.phone} onChange={set('phone')} /></Field>
            <Field label="Qualification"><TextInput value={f.qualification} onChange={set('qualification')} /></Field>
            <Field label="Temporary password (8+ characters, letters and numbers)"><TextInput type="password" value={f.password} onChange={set('password')} required minLength={8} /></Field>
            <button className="btn" disabled={busy}>Create account</button>
          </form>
        </Modal>
      )}
    </>
  )
}
