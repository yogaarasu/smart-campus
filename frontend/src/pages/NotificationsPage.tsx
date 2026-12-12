import { listNotices, markRead } from '../api/misc'
import { useAsync } from '../hooks/useAsync'
import { Empty, Loading, PageHeader } from '../components/ui'
import { fmtDate } from '../utils/format'

export default function NotificationsPage() {
  const { data, loading, reload } = useAsync(listNotices, [])
  if (loading) return <Loading />
  return (
    <>
      <PageHeader title="Notifications" />
      {(data ?? []).length === 0 ? <Empty text="You are all caught up." /> : (
        <ul className="space-y-2">{(data ?? []).map((n) => (
          <li key={n.id} className={`panel flex justify-between gap-3 ${n.read ? '' : 'border-l-4 border-l-marker'}`}>
            <div><p className="font-semibold text-sm">{n.title}</p><p className="text-sm text-slate-600">{n.body}</p><p className="text-xs text-slate-400 mt-1">{fmtDate(n.createdAt)}</p></div>
            {!n.read && <button className="btn-ghost h-fit" onClick={() => markRead(n.id).then(reload)}>Mark read</button>}
          </li>))}</ul>)}
    </>
  )
}
