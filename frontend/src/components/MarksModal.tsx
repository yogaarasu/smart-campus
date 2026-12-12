import { useEffect, useState } from 'react'
import { listMarks, saveMarks } from '../api/exams'
import { listStudents } from '../api/people'
import { useAction } from '../hooks/useAction'
import { useAsync } from '../hooks/useAsync'
import { Exam } from '../types'
import { Modal } from './Modal'
import { Loading, TextInput } from './ui'

/** Mark entry sheet: internal and external marks per student, validated against the exam maximums. */
export function MarksModal({ exam, onClose, onSaved }: { exam: Exam; onClose: () => void; onSaved: () => void }) {
  const roster = useAsync(() => listStudents({ classId: exam.classId, size: 100 }), [exam.id])
  const marks = useAsync(() => listMarks(exam.id), [exam.id])
  const [vals, setVals] = useState<Record<string, { i: string; e: string }>>({})
  const { busy, run } = useAction()

  useEffect(() => {
    const v: Record<string, { i: string; e: string }> = {}
    ;(roster.data?.content ?? []).forEach((s) => { v[s.id] = { i: '', e: '' } })
    ;(marks.data ?? []).forEach((m) => { v[m.studentId] = { i: String(m.internal), e: String(m.external) } })
    setVals(v)
  }, [roster.data, marks.data])

  const save = async () => {
    const rows = Object.entries(vals).filter(([, v]) => v.i !== '' && v.e !== '').map(([studentId, v]) => ({ studentId, internal: +v.i, external: +v.e }))
    if (await run(() => saveMarks(exam.id, rows), `${rows.length} marks saved`)) { onSaved(); onClose() }
  }
  const set = (id: string, k: 'i' | 'e', val: string) => setVals({ ...vals, [id]: { ...vals[id], [k]: val } })

  return (
    <Modal title={`${exam.subjectCode} marks`} onClose={onClose}>
      {roster.loading || marks.loading ? <Loading /> : (
        <>
          <table className="w-full text-sm mb-4">
            <thead><tr><th className="th">Student</th><th className="th">Internal /{exam.internalMax}</th><th className="th">External /{exam.externalMax}</th></tr></thead>
            <tbody>{(roster.data?.content ?? []).map((s) => (
              <tr key={s.id}><td className="td">{s.registrationNumber}<br /><span className="text-xs text-slate-600">{s.name}</span></td>
                <td className="td"><TextInput type="number" min={0} max={exam.internalMax} value={vals[s.id]?.i ?? ''} onChange={(e) => set(s.id, 'i', e.target.value)} aria-label={`Internal marks for ${s.name}`} /></td>
                <td className="td"><TextInput type="number" min={0} max={exam.externalMax} value={vals[s.id]?.e ?? ''} onChange={(e) => set(s.id, 'e', e.target.value)} aria-label={`External marks for ${s.name}`} /></td></tr>))}</tbody>
          </table>
          <button className="btn" disabled={busy} onClick={save}>Save marks</button>
        </>
      )}
    </Modal>
  )
}
