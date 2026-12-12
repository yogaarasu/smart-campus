import { FormEvent, useState } from 'react'
import { createExam, examRequests, examsForMe, listExams, reviewRequest, workflow } from '../api/exams'
import { listStaff } from '../api/people'
import { useAuth } from '../context/AuthContext'
import { useAction } from '../hooks/useAction'
import { useAsync } from '../hooks/useAsync'
import { useClasses } from '../hooks/useClasses'
import { ClassPicker } from '../components/ClassPicker'
import { MarksModal } from '../components/MarksModal'
import { Modal } from '../components/Modal'
import { Badge, Column, Field, Loading, PageHeader, Select, Table, TextInput } from '../components/ui'
import { label } from '../utils/format'
import { Exam } from '../types'

const TONE: Record<string, 'ok' | 'warn' | 'info'> = { DRAFT: 'info', MARKS_SUBMITTED: 'warn', REVIEWED: 'warn', PUBLISHED: 'ok' }
const blank = { semester: 1, subjectCode: '', subjectName: '', internalMax: 25, externalMax: 75, passMark: 40, markEntryStaffId: '' }

export default function ExamsPage() {
  const { user } = useAuth()
  const manager = user!.role === 'HOD' || user!.role === 'TUTOR'
  const classes = useClasses()
  const [classId, setClassId] = useState('')
  const exams = useAsync(() => (manager ? listExams(classId) : examsForMe()), [classId, manager], manager ? !!classId : true)
  const staff = useAsync(() => listStaff(user!.departmentId!), [], manager)
  const { busy, run } = useAction()
  const [creating, setCreating] = useState(false)
  const [f, setF] = useState(blank)
  const [marksFor, setMarksFor] = useState<Exam | null>(null)
  const [queriesFor, setQueriesFor] = useState<Exam | null>(null)
  const queries = useAsync(() => examRequests(queriesFor!.id), [queriesFor?.id], !!queriesFor)

  const step = (e: Exam, s: 'submit' | 'review' | 'publish', msg: string) => run(() => workflow(e.id, s), msg).then(exams.reload)
  const create = async (ev: FormEvent) => { ev.preventDefault(); if (await run(() => createExam({ ...f, classId }), 'Examination created')) { setCreating(false); setF(blank); exams.reload() } }
  const num = (k: keyof typeof blank) => (e: { target: { value: string } }) => setF({ ...f, [k]: +e.target.value })
  const txt = (k: keyof typeof blank) => (e: { target: { value: string } }) => setF({ ...f, [k]: e.target.value })

  const cols: Column<Exam>[] = [
    { head: 'Sem', cell: (e) => e.semester }, { head: 'Subject', cell: (e) => `${e.subjectCode} ${e.subjectName}` },
    { head: 'Max (int/ext/total)', cell: (e) => `${e.internalMax}/${e.externalMax}/${e.totalMax}` }, { head: 'Pass', cell: (e) => e.passMark },
    { head: 'Status', cell: (e) => <Badge tone={TONE[e.status]}>{label(e.status)}</Badge> },
    { head: 'Actions', cell: (e) => (
      <div className="flex flex-wrap gap-1">
        {(e.status === 'DRAFT' || (manager && e.status === 'MARKS_SUBMITTED')) && <button className="btn-ghost" onClick={() => setMarksFor(e)}>Enter marks</button>}
        {e.status === 'DRAFT' && <button className="btn-ghost" disabled={busy} onClick={() => step(e, 'submit', 'Marks submitted for review')}>Submit</button>}
        {manager && e.status === 'MARKS_SUBMITTED' && <button className="btn-ghost" disabled={busy} onClick={() => step(e, 'review', 'Marked as reviewed')}>Review</button>}
        {user!.role === 'HOD' && e.status === 'REVIEWED' && <button className="btn" disabled={busy} onClick={() => step(e, 'publish', 'Results published')}>Approve and publish</button>}
        {manager && <button className="btn-ghost" onClick={() => setQueriesFor(e)}>Queries</button>}
      </div>) },
  ]
  return (
    <>
      <PageHeader title="Examinations and results" hint="Staff enter marks, the tutor reviews them, and the HOD approves and publishes. Students see only published results."
        actions={manager && <button className="btn" disabled={!classId} onClick={() => setCreating(true)}>New examination</button>} />
      {manager && <div className="mb-4"><ClassPicker classes={classes.data ?? []} value={classId} onChange={setClassId} /></div>}
      {exams.loading ? <Loading /> : <Table rows={exams.data ?? []} cols={cols} empty={manager ? 'No examinations for this class yet.' : 'No examinations are assigned to you.'} />}

      {marksFor && <MarksModal exam={marksFor} onClose={() => setMarksFor(null)} onSaved={exams.reload} />}
      {creating && (
        <Modal title="New examination" onClose={() => setCreating(false)}>
          <form onSubmit={create}>
            <Field label="Semester"><TextInput type="number" min={1} max={12} value={f.semester} onChange={num('semester')} required /></Field>
            <Field label="Subject code"><TextInput value={f.subjectCode} onChange={txt('subjectCode')} required /></Field>
            <Field label="Subject name"><TextInput value={f.subjectName} onChange={txt('subjectName')} required /></Field>
            <div className="grid grid-cols-3 gap-2">
              <Field label="Internal max"><TextInput type="number" min={0} value={f.internalMax} onChange={num('internalMax')} /></Field>
              <Field label="External max"><TextInput type="number" min={0} value={f.externalMax} onChange={num('externalMax')} /></Field>
              <Field label="Pass mark"><TextInput type="number" min={0} value={f.passMark} onChange={num('passMark')} /></Field>
            </div>
            <p className="text-xs text-slate-600 mb-3">Total maximum: {f.internalMax + f.externalMax}</p>
            <Field label="Staff who will enter marks"><Select value={f.markEntryStaffId} onChange={txt('markEntryStaffId')} required><option value="">Choose</option>{(staff.data ?? []).map((s) => <option key={s.userId} value={s.userId}>{s.name}</option>)}</Select></Field>
            <button className="btn" disabled={busy}>Create examination</button>
          </form>
        </Modal>
      )}
      {queriesFor && (
        <Modal title={`Queries for ${queriesFor.subjectCode}`} onClose={() => setQueriesFor(null)}>
          <p className="text-xs text-slate-600 mb-3">Student queries are for verification only. Official marks change only through mark entry before publishing.</p>
          {(queries.data ?? []).length === 0 && <p className="text-sm">No queries raised.</p>}
          {(queries.data ?? []).map((q: any) => (
            <div key={q.id} className="border-b py-2 text-sm">
              <p>{q.message}</p><p className="text-xs text-slate-600">Claimed internal {q.claimedInternal}, external {q.claimedExternal} · <Badge tone="info">{label(q.status)}</Badge></p>
              {q.status === 'OPEN' && <div className="flex gap-2 mt-2">
                <button className="btn-ghost" onClick={() => run(() => reviewRequest(q.id, { status: 'VERIFIED' }), 'Marked verified').then(queries.reload)}>Mark verified</button>
                <button className="btn-ghost" onClick={() => run(() => reviewRequest(q.id, { status: 'REJECTED' }), 'Query closed').then(queries.reload)}>Close query</button></div>}
            </div>))}
        </Modal>
      )}
    </>
  )
}
