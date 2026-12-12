import { ChangeEvent, FormEvent, useRef, useState } from 'react'
import { createStudent, importStudents, listStudents, updateStudent, uploadStudentFile } from '../api/people'
import { openFile } from '../api/client'
import { useAsync } from '../hooks/useAsync'
import { useAction } from '../hooks/useAction'
import { useClasses } from '../hooks/useClasses'
import { ClassPicker } from '../components/ClassPicker'
import { Column, ErrorNote, Field, Loading, PageHeader, Pager, Table, TextInput } from '../components/ui'
import { Modal } from '../components/Modal'
import { useToast } from '../context/ToastContext'
import { Student } from '../types'

const blank = { registrationNumber: '', name: '', email: '', phone: '', parentName: '', address: '', bloodGroup: '', dob: '', password: '' }

export default function StudentsPage() {
  const classes = useClasses()
  const toast = useToast()
  const [classId, setClassId] = useState('')
  const [q, setQ] = useState('')
  const [page, setPage] = useState(0)
  const list = useAsync(() => listStudents({ classId, q, page, size: 15 }), [classId, q, page], !!classId)
  const { busy, run } = useAction()
  const [editing, setEditing] = useState<Student | null>(null)
  const [adding, setAdding] = useState(false)
  const [f, setF] = useState<Record<string, string>>(blank)
  const fileRef = useRef<HTMLInputElement>(null)
  const set = (k: string) => (e: { target: { value: string } }) => setF({ ...f, [k]: e.target.value })

  const open = (s: Student | null) => { setEditing(s); setAdding(true); setF(s ? { ...blank, ...Object.fromEntries(Object.entries(s).map(([k, v]) => [k, v == null ? '' : String(v)])) } : blank) }
  const save = async (e: FormEvent) => {
    e.preventDefault()
    const body = { ...f, dob: f.dob || null, classId }
    const ok = editing ? await run(() => updateStudent(editing.id, body), 'Student updated') : await run(() => createStudent(body), 'Student added')
    if (ok) { setAdding(false); list.reload() }
  }
  const upload = (s: Student, kind: 'photo' | 'signature') => (e: ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0]
    if (file) run(() => uploadStudentFile(s.id, kind, file), kind === 'photo' ? 'Photo saved' : 'Signature saved').then(() => list.reload())
  }
  const doImport = async (e: ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0]; if (!file) return
    try { const r = await importStudents(classId, file); toast.success(`${r.created} students imported`); r.errors.slice(0, 3).forEach(toast.error); list.reload() }
    catch { toast.error('Import failed. Use the .xlsx template: RegNo, Name, Email, Phone, Password') }
    e.target.value = ''
  }

  const cols: Column<Student>[] = [
    { head: 'Reg. no', cell: (s) => s.registrationNumber }, { head: 'Name', cell: (s) => s.name }, { head: 'Phone', cell: (s) => s.phone ?? '-' },
    { head: 'Photo', cell: (s) => <label className="btn-ghost cursor-pointer">{s.photoFile ? 'Replace' : 'Upload'}<input type="file" accept="image/png,image/jpeg" className="sr-only" onChange={upload(s, 'photo')} /></label> },
    { head: 'Signature', cell: (s) => <label className="btn-ghost cursor-pointer">Upload<input type="file" accept="image/png,image/jpeg" className="sr-only" onChange={upload(s, 'signature')} /></label> },
    { head: '', cell: (s) => <div className="flex gap-2"><button className="btn-ghost" onClick={() => open(s)}>Edit</button><button className="btn-ghost" onClick={() => openFile(`/id-cards/student/${s.id}/pdf`).catch(() => toast.error('Could not open ID card'))}>ID card</button></div> },
  ]
  return (
    <>
      <PageHeader title="Students" hint="Registration number is the student's login name. Upload a passport photo and signature for the ID card."
        actions={<>
          <button className="btn-ghost" disabled={!classId} onClick={() => openFile('/export/students.xlsx', { classId }, 'students.xlsx')}>Export Excel</button>
          <button className="btn-ghost" disabled={!classId} onClick={() => fileRef.current?.click()}>Import Excel</button>
          <input ref={fileRef} type="file" accept=".xlsx" className="sr-only" onChange={doImport} />
          <button className="btn" disabled={!classId} onClick={() => open(null)}>Add student</button></>} />
      <div className="grid sm:grid-cols-2 gap-3 mb-4">
        <ClassPicker classes={classes.data ?? []} value={classId} onChange={(id) => { setClassId(id); setPage(0) }} />
        <div className="max-w-md"><label className="label" htmlFor="q">Search by name</label><TextInput id="q" value={q} onChange={(e) => { setQ(e.target.value); setPage(0) }} placeholder="Start typing a name" /></div>
      </div>
      <ErrorNote text={list.error} />
      {list.loading ? <Loading /> : <><Table rows={list.data?.content ?? []} cols={cols} empty="No students in this class yet." /><Pager page={page} pages={list.data?.totalPages ?? 0} onChange={setPage} /></>}
      {adding && (
        <Modal title={editing ? 'Edit student' : 'Add student'} onClose={() => setAdding(false)}>
          <form onSubmit={save}>
            <Field label="Registration number"><TextInput value={f.registrationNumber} onChange={set('registrationNumber')} required disabled={!!editing} pattern="[A-Za-z0-9]{4,30}" /></Field>
            <Field label="Full name"><TextInput value={f.name} onChange={set('name')} required /></Field>
            <Field label="Email"><TextInput type="email" value={f.email} onChange={set('email')} /></Field>
            <Field label="Phone"><TextInput value={f.phone} onChange={set('phone')} /></Field>
            <Field label="Parent or guardian"><TextInput value={f.parentName} onChange={set('parentName')} /></Field>
            <Field label="Address"><TextInput value={f.address} onChange={set('address')} /></Field>
            <Field label="Blood group"><TextInput value={f.bloodGroup} onChange={set('bloodGroup')} maxLength={5} /></Field>
            <Field label="Date of birth"><TextInput type="date" value={f.dob} onChange={set('dob')} /></Field>
            {!editing && <Field label="Temporary password (8+ characters, letters and numbers)"><TextInput type="password" value={f.password} onChange={set('password')} required minLength={8} /></Field>}
            <button className="btn" disabled={busy}>{editing ? 'Save changes' : 'Add student'}</button>
          </form>
        </Modal>
      )}
    </>
  )
}
