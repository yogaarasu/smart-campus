import { FormEvent, useState } from 'react'
import { assignSubject, createSubject, listAssignments, listStaff, listSubjects } from '../api/people'
import { useAuth } from '../context/AuthContext'
import { useAsync } from '../hooks/useAsync'
import { useAction } from '../hooks/useAction'
import { useClasses } from '../hooks/useClasses'
import { ClassPicker } from '../components/ClassPicker'
import { Field, PageHeader, Select, Table, TextInput } from '../components/ui'

export default function SubjectsPage() {
  const { user } = useAuth()
  const dept = user!.departmentId!
  const subjects = useAsync(() => listSubjects(dept), [])
  const staff = useAsync(() => listStaff(dept), [])
  const classes = useClasses()
  const [classId, setClassId] = useState('')
  const assignments = useAsync(() => listAssignments(classId), [classId], !!classId)
  const { busy, run } = useAction()
  const [sub, setSub] = useState({ code: '', name: '' })
  const [a, setA] = useState({ subjectId: '', staffUserId: '' })

  const addSubject = async (e: FormEvent) => { e.preventDefault(); if (await run(() => createSubject({ ...sub, departmentId: dept }), 'Subject added')) { setSub({ code: '', name: '' }); subjects.reload() } }
  const assign = async (e: FormEvent) => { e.preventDefault(); if (await run(() => assignSubject({ classId, ...a }), 'Staff assigned')) assignments.reload() }
  const name = (id: string) => subjects.data?.find((s) => s.id === id)
  const person = (id: string) => staff.data?.find((s) => s.userId === id)?.name ?? id

  return (
    <>
      <PageHeader title="Subjects and teaching staff" hint="Staff must be assigned to a subject in a class before they can appear on the timetable or receive attendance permission." />
      <div className="grid md:grid-cols-2 gap-4">
        {user!.role === 'HOD' && (
          <form onSubmit={addSubject} className="panel">
            <h2 className="font-bold mb-3">Add subject</h2>
            <Field label="Subject code"><TextInput value={sub.code} onChange={(e) => setSub({ ...sub, code: e.target.value })} required maxLength={20} /></Field>
            <Field label="Subject name"><TextInput value={sub.name} onChange={(e) => setSub({ ...sub, name: e.target.value })} required /></Field>
            <button className="btn" disabled={busy}>Add subject</button>
          </form>
        )}
        <form onSubmit={assign} className="panel">
          <h2 className="font-bold mb-3">Assign staff to a class</h2>
          <ClassPicker classes={classes.data ?? []} value={classId} onChange={setClassId} />
          <div className="mt-3"><Field label="Subject"><Select value={a.subjectId} onChange={(e) => setA({ ...a, subjectId: e.target.value })} required><option value="">Choose</option>{(subjects.data ?? []).map((s) => <option key={s.id} value={s.id}>{s.code} - {s.name}</option>)}</Select></Field></div>
          <Field label="Staff"><Select value={a.staffUserId} onChange={(e) => setA({ ...a, staffUserId: e.target.value })} required><option value="">Choose</option>{(staff.data ?? []).filter((s) => s.role !== 'HOD').map((s) => <option key={s.userId} value={s.userId}>{s.name}</option>)}</Select></Field>
          <button className="btn" disabled={busy || !classId}>Assign</button>
        </form>
      </div>
      <h2 className="font-bold mt-6 mb-2">Assigned in this class</h2>
      <Table rows={assignments.data ?? []} empty="No staff assigned to subjects in this class yet."
        cols={[{ head: 'Subject', cell: (r) => `${name(r.subjectId)?.code ?? ''} ${name(r.subjectId)?.name ?? ''}` }, { head: 'Staff', cell: (r) => person(r.staffUserId) }]} />
    </>
  )
}
