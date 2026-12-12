import { FormEvent, useState } from 'react'
import { deleteSlot, saveSlot, weekTimetable } from '../api/timetable'
import { listAssignments, listStaff, listSubjects, myStudent } from '../api/people'
import { useAuth } from '../context/AuthContext'
import { useAsync } from '../hooks/useAsync'
import { useAction } from '../hooks/useAction'
import { useClasses } from '../hooks/useClasses'
import { ClassPicker } from '../components/ClassPicker'
import { Modal, ConfirmDialog } from '../components/Modal'
import { Field, Loading, PageHeader, Select, TextInput } from '../components/ui'
import { DAYS, PERIODS, label } from '../utils/format'
import { Slot } from '../types'

const DEFAULT_TIMES = [['09:00', '09:50'], ['09:50', '10:40'], ['11:00', '11:50'], ['11:50', '12:40'], ['13:30', '14:20']]

export default function TimetablePage() {
  const { user } = useAuth()
  const canEdit = user!.role === 'HOD' || user!.role === 'TUTOR'
  const classes = useClasses()
  const [pickedClass, setPickedClass] = useState('')
  const me = useAsync(myStudent, [], user!.role === 'STUDENT')
  const classId = user!.role === 'STUDENT' ? me.data?.classId ?? '' : pickedClass
  const week = useAsync(() => weekTimetable(classId), [classId], !!classId)
  const subjects = useAsync(() => listSubjects(user!.departmentId!), [], canEdit)
  const staff = useAsync(() => listStaff(user!.departmentId!), [], canEdit)
  const assigns = useAsync(() => listAssignments(classId), [classId], canEdit && !!classId)
  const { busy, run } = useAction()
  const [cell, setCell] = useState<{ day: string; period: number; slot?: Slot } | null>(null)
  const [pair, setPair] = useState('')
  const [times, setTimes] = useState(['09:00', '09:50'])
  const [removing, setRemoving] = useState<Slot | null>(null)

  const find = (d: string, p: number) => week.data?.find((s) => s.dayOfWeek === d && s.period === p)
  const openCell = (day: string, period: number) => {
    if (!canEdit) return
    const slot = find(day, period)
    setCell({ day, period, slot })
    setPair(slot ? `${slot.subjectId}|${slot.staffUserId}` : '')
    setTimes(slot ? [slot.startTime.slice(0, 5), slot.endTime.slice(0, 5)] : DEFAULT_TIMES[period - 1])
  }
  const save = async (e: FormEvent) => {
    e.preventDefault()
    const [subjectId, staffUserId] = pair.split('|')
    if (await run(() => saveSlot({ classId, dayOfWeek: cell!.day, period: cell!.period, subjectId, staffUserId, startTime: times[0], endTime: times[1] }), 'Timetable saved')) { setCell(null); week.reload() }
  }
  const subjName = (id: string) => subjects.data?.find((s) => s.id === id)
  const staffName = (id: string) => staff.data?.find((s) => s.userId === id)?.name ?? ''

  return (
    <>
      <PageHeader title="Weekly timetable" hint={canEdit ? 'Select a cell to set the subject and staff for that hour.' : 'Your five hours for each day.'} />
      {user!.role !== 'STUDENT' && <div className="mb-4"><ClassPicker classes={classes.data ?? []} value={pickedClass} onChange={setPickedClass} /></div>}
      {week.loading ? <Loading /> : (
        <div className="overflow-x-auto bg-white border border-slate-200 rounded">
          <table className="w-full min-w-[720px]">
            <thead><tr><th className="th">Day</th>{PERIODS.map((p) => <th key={p} className="th">Hour {p}</th>)}</tr></thead>
            <tbody>
              {DAYS.map((d) => (
                <tr key={d}>
                  <th className="td text-left font-semibold">{label(d)}</th>
                  {PERIODS.map((p) => {
                    const s = find(d, p)
                    return (
                      <td key={p} className="td align-top">
                        <button disabled={!canEdit} onClick={() => openCell(d, p)} className={`w-full text-left rounded p-1 ${canEdit ? 'hover:bg-slate-50' : ''}`}>
                          {s ? (<><span className="block font-semibold">{s.subjectCode}</span><span className="block text-xs text-slate-600">{s.subjectName}</span><span className="block text-xs text-slate-500">{s.staffName}</span><span className="block text-xs text-slate-400">{s.startTime.slice(0, 5)}–{s.endTime.slice(0, 5)}</span></>)
                            : <span className="text-xs text-slate-400">{canEdit ? 'Add' : '-'}</span>}
                        </button>
                      </td>
                    )
                  })}
                </tr>))}
            </tbody>
          </table>
        </div>
      )}
      {cell && (
        <Modal title={`${label(cell.day)}, hour ${cell.period}`} onClose={() => setCell(null)}>
          <form onSubmit={save}>
            <Field label="Subject and staff">
              <Select value={pair} onChange={(e) => setPair(e.target.value)} required>
                <option value="">Choose</option>
                {(assigns.data ?? []).map((a) => <option key={a.id} value={`${a.subjectId}|${a.staffUserId}`}>{subjName(a.subjectId)?.code} {subjName(a.subjectId)?.name} — {staffName(a.staffUserId)}</option>)}
              </Select>
            </Field>
            {(assigns.data ?? []).length === 0 && <p className="text-sm text-slate-600 mb-3">No staff are assigned to subjects in this class. Use the Subjects page first.</p>}
            <div className="grid grid-cols-2 gap-3">
              <Field label="Starts"><TextInput type="time" value={times[0]} onChange={(e) => setTimes([e.target.value, times[1]])} required /></Field>
              <Field label="Ends"><TextInput type="time" value={times[1]} onChange={(e) => setTimes([times[0], e.target.value])} required /></Field>
            </div>
            <div className="flex gap-2"><button className="btn" disabled={busy}>Save hour</button>
              {cell.slot && <button type="button" className="btn-danger" onClick={() => { setRemoving(cell.slot!); setCell(null) }}>Remove</button>}</div>
          </form>
        </Modal>
      )}
      {removing && <ConfirmDialog title="Remove this hour?" text={`${removing.subjectName} will no longer appear on the timetable.`} confirmLabel="Remove"
        onCancel={() => setRemoving(null)} onConfirm={async () => { await run(() => deleteSlot(removing.id), 'Hour removed'); setRemoving(null); week.reload() }} />}
    </>
  )
}
