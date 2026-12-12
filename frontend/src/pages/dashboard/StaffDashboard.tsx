import { Link } from 'react-router-dom'
import { myTeaching } from '../../api/timetable'
import { useClasses } from '../../hooks/useClasses'
import { useAsync } from '../../hooks/useAsync'
import { Empty, Loading, PageHeader } from '../../components/ui'
import { DAYS } from '../../utils/format'

/** Tutor and subject-staff home: today's teaching slots and the classes they can work in. */
export default function StaffDashboard() {
  const slots = useAsync(myTeaching, [])
  const classes = useClasses()
  const day = DAYS[(new Date().getDay() + 6) % 7]
  const todays = (slots.data ?? []).filter((s) => s.dayOfWeek === day).sort((a, b) => a.period - b.period)
  if (slots.loading) return <Loading />
  return (
    <>
      <PageHeader title="Today" hint="Your hours today and the classes you can open." />
      {todays.length === 0 ? <Empty text="You have no hours scheduled today." /> : (
        <div className="grid sm:grid-cols-2 lg:grid-cols-3 gap-3 mb-6">
          {todays.map((s) => (
            <div key={s.id} className="panel border-l-4 border-l-teal">
              <p className="text-sm text-slate-600">Hour {s.period} · {s.startTime.slice(0, 5)}–{s.endTime.slice(0, 5)}</p>
              <p className="font-bold">{s.subjectName}</p>
              <p className="text-xs text-slate-500 mb-3">{s.subjectCode}</p>
              <div className="flex gap-2"><Link className="btn" to="/attendance/mark">Mark attendance</Link><Link className="btn-ghost" to="/class-updates">Update class</Link></div>
            </div>
          ))}
        </div>
      )}
      <h2 className="font-bold mb-2">Your classes</h2>
      <ul className="panel divide-y">{(classes.data ?? []).map((c) => <li key={c.id} className="py-2 text-sm">{c.displayName}</li>)}
        {!classes.loading && (classes.data ?? []).length === 0 && <li className="py-2 text-sm text-slate-600">No class has been assigned to you yet.</li>}</ul>
    </>
  )
}
