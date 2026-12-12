import { FormEvent, useState } from 'react'
import { assignHod, createDepartment, listDepartments } from '../api/org'
import { useAsync } from '../hooks/useAsync'
import { useAction } from '../hooks/useAction'
import { Badge, Column, ErrorNote, Field, Loading, PageHeader, Table, TextInput } from '../components/ui'
import { Modal } from '../components/Modal'
import { Department } from '../types'

export default function DepartmentsPage() {
  const { data, loading, error, reload } = useAsync(listDepartments, [])
  const { busy, run } = useAction()
  const [creating, setCreating] = useState(false)
  const [hodFor, setHodFor] = useState<Department | null>(null)
  const [form, setForm] = useState({ name: '', code: '' })
  const [hod, setHod] = useState({ username: '', fullName: '', email: '', employeeId: '', password: '' })

  const save = async (e: FormEvent) => {
    e.preventDefault()
    if (await run(() => createDepartment(form), 'Department created')) { setCreating(false); setForm({ name: '', code: '' }); reload() }
  }
  const saveHod = async (e: FormEvent) => {
    e.preventDefault()
    if (await run(() => assignHod(hodFor!.id, hod), 'HOD account created')) { setHodFor(null); reload() }
  }
  const cols: Column<Department>[] = [
    { head: 'Code', cell: (d) => d.code }, { head: 'Department', cell: (d) => d.name },
    { head: 'HOD', cell: (d) => d.hodUserId ? <Badge tone="ok">Assigned</Badge> : <button className="btn-ghost" onClick={() => setHodFor(d)}>Assign HOD</button> },
  ]
  return (
    <>
      <PageHeader title="Departments" hint="Create departments and give each one an HOD account." actions={<button className="btn" onClick={() => setCreating(true)}>New department</button>} />
      <ErrorNote text={error} />
      {loading ? <Loading /> : <Table rows={data ?? []} cols={cols} empty="No departments yet. Create the first one." />}
      {creating && (
        <Modal title="New department" onClose={() => setCreating(false)}>
          <form onSubmit={save}>
            <Field label="Name"><TextInput value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required maxLength={120} /></Field>
            <Field label="Code (2-10 letters or digits)"><TextInput value={form.code} onChange={(e) => setForm({ ...form, code: e.target.value })} required pattern="[A-Za-z0-9]{2,10}" /></Field>
            <button className="btn" disabled={busy}>Create department</button>
          </form>
        </Modal>
      )}
      {hodFor && (
        <Modal title={`Assign HOD to ${hodFor.name}`} onClose={() => setHodFor(null)}>
          <form onSubmit={saveHod}>
            {(['fullName', 'username', 'email', 'employeeId'] as const).map((k) => (
              <Field key={k} label={{ fullName: 'Full name', username: 'Username', email: 'Email', employeeId: 'Employee ID' }[k]}>
                <TextInput value={hod[k]} onChange={(e) => setHod({ ...hod, [k]: e.target.value })} required={k !== 'email'} />
              </Field>))}
            <Field label="Temporary password (8+ characters, letters and numbers)"><TextInput type="password" value={hod.password} onChange={(e) => setHod({ ...hod, password: e.target.value })} required minLength={8} /></Field>
            <button className="btn" disabled={busy}>Create HOD account</button>
          </form>
        </Modal>
      )}
    </>
  )
}
