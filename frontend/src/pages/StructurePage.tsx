import { FormEvent, useState } from 'react'
import { assignTutor, createClass, createProgramme, createSession, listProgrammes, listSessions } from '../api/org'
import { listStaff } from '../api/people'
import { useAuth } from '../context/AuthContext'
import { useAsync } from '../hooks/useAsync'
import { useAction } from '../hooks/useAction'
import { useClasses } from '../hooks/useClasses'
import { Column, Field, Loading, PageHeader, Select, Table, TextInput, Badge } from '../components/ui'
import { Modal } from '../components/Modal'
import { ClassRoom } from '../types'

type Dialog = null | 'programme' | 'session' | 'class' | ClassRoom

export default function StructurePage() {
  const { user } = useAuth()
  const dept = user!.departmentId!
  const programmes = useAsync(() => listProgrammes(dept), [])
  const sessions = useAsync(listSessions, [])
  const classes = useClasses()
  const staff = useAsync(() => listStaff(dept), [])
  const { busy, run } = useAction()
  const [dialog, setDialog] = useState<Dialog>(null)
  const [prog, setProg] = useState({ type: 'UG', name: '' })
  const [sess, setSess] = useState({ name: '', startDate: '', endDate: '' })
  const [cls, setCls] = useState({ programmeId: '', sessionId: '', studyYear: 1, shift: 'MORNING', section: 'A' })
  const [tutor, setTutor] = useState('')

  const close = () => setDialog(null)
  const submit = (fn: () => Promise<unknown>, ok: string, after: () => void) => async (e: FormEvent) => { e.preventDefault(); if (await run(fn, ok)) { close(); after() } }
  const tutors = (staff.data ?? []).filter((s) => s.role === 'TUTOR')
  const cols: Column<ClassRoom>[] = [
    { head: 'Class', cell: (c) => c.displayName },
    { head: 'Tutor', cell: (c) => { const t = tutors.find((x) => x.userId === c.tutorUserId); return t ? t.name : <Badge tone="warn">Not assigned</Badge> } },
    { head: '', cell: (c) => <button className="btn-ghost" onClick={() => { setTutor(c.tutorUserId ?? ''); setDialog(c) }}>Assign tutor</button> },
  ]
  if (programmes.loading || classes.loading) return <Loading />
  return (
    <>
      <PageHeader title="Programmes and classes" hint="Programme, academic session, study year, shift and section make up a class. A class can have just one shift."
        actions={<><button className="btn-ghost" onClick={() => setDialog('programme')}>New programme</button><button className="btn-ghost" onClick={() => setDialog('session')}>New session</button><button className="btn" onClick={() => setDialog('class')}>New class</button></>} />
      <p className="text-sm mb-3"><strong>Programmes:</strong> {(programmes.data ?? []).map((p) => `${p.type} ${p.name}`).join(', ') || 'none yet'} · <strong>Sessions:</strong> {(sessions.data ?? []).map((s) => s.name).join(', ') || 'none yet'}</p>
      <Table rows={classes.data ?? []} cols={cols} empty="No classes yet. Add a programme and a session first, then create a class." />

      {dialog === 'programme' && <Modal title="New programme" onClose={close}><form onSubmit={submit(() => createProgramme({ ...prog, departmentId: dept }), 'Programme created', programmes.reload)}>
        <Field label="Level"><Select value={prog.type} onChange={(e) => setProg({ ...prog, type: e.target.value })}><option>UG</option><option>PG</option></Select></Field>
        <Field label="Name (for example B.Sc Computer Science)"><TextInput value={prog.name} onChange={(e) => setProg({ ...prog, name: e.target.value })} required /></Field>
        <button className="btn" disabled={busy}>Create programme</button></form></Modal>}

      {dialog === 'session' && <Modal title="New academic session" onClose={close}><form onSubmit={submit(() => createSession(sess), 'Session created', sessions.reload)}>
        <Field label="Name (for example 2026-27)"><TextInput value={sess.name} onChange={(e) => setSess({ ...sess, name: e.target.value })} required /></Field>
        <Field label="Starts"><TextInput type="date" value={sess.startDate} onChange={(e) => setSess({ ...sess, startDate: e.target.value })} required /></Field>
        <Field label="Ends"><TextInput type="date" value={sess.endDate} onChange={(e) => setSess({ ...sess, endDate: e.target.value })} required /></Field>
        <button className="btn" disabled={busy}>Create session</button></form></Modal>}

      {dialog === 'class' && <Modal title="New class" onClose={close}><form onSubmit={submit(() => createClass(cls), 'Class created', classes.reload)}>
        <Field label="Programme"><Select value={cls.programmeId} onChange={(e) => setCls({ ...cls, programmeId: e.target.value })} required><option value="">Choose</option>{(programmes.data ?? []).map((p) => <option key={p.id} value={p.id}>{p.type} {p.name}</option>)}</Select></Field>
        <Field label="Academic session"><Select value={cls.sessionId} onChange={(e) => setCls({ ...cls, sessionId: e.target.value })} required><option value="">Choose</option>{(sessions.data ?? []).map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}</Select></Field>
        <Field label="Study year"><Select value={cls.studyYear} onChange={(e) => setCls({ ...cls, studyYear: +e.target.value })}>{[1, 2, 3, 4, 5, 6].map((y) => <option key={y} value={y}>Year {y}</option>)}</Select></Field>
        <Field label="Shift"><Select value={cls.shift} onChange={(e) => setCls({ ...cls, shift: e.target.value })}><option value="MORNING">Morning</option><option value="AFTERNOON">Afternoon</option></Select></Field>
        <Field label="Section"><TextInput value={cls.section} onChange={(e) => setCls({ ...cls, section: e.target.value })} required maxLength={10} /></Field>
        <button className="btn" disabled={busy}>Create class</button></form></Modal>}

      {dialog && typeof dialog === 'object' && <Modal title={`Tutor for ${dialog.displayName}`} onClose={close}>
        <form onSubmit={submit(() => assignTutor(dialog.id, tutor), 'Tutor assigned', classes.reload)}>
          <Field label="Tutor"><Select value={tutor} onChange={(e) => setTutor(e.target.value)} required><option value="">Choose a tutor</option>{tutors.map((t) => <option key={t.userId} value={t.userId}>{t.name}</option>)}</Select></Field>
          {tutors.length === 0 && <p className="text-sm text-slate-600 mb-3">Add faculty with the Tutor role first.</p>}
          <button className="btn" disabled={busy || !tutor}>Assign tutor</button></form></Modal>}
    </>
  )
}
