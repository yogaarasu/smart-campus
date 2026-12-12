import { InputHTMLAttributes, ReactNode, SelectHTMLAttributes } from 'react'

export function PageHeader({ title, hint, actions }: { title: string; hint?: string; actions?: ReactNode }) {
  return (
    <div className="flex flex-wrap items-end justify-between gap-3 mb-4">
      <div>
        <h1 className="text-xl font-bold">{title}</h1>
        {hint && <p className="text-sm text-slate-600 mt-1 max-w-2xl">{hint}</p>}
      </div>
      <div className="flex gap-2 flex-wrap">{actions}</div>
    </div>
  )
}

export function Loading({ text = 'Loading' }: { text?: string }) {
  return <p className="text-sm text-slate-500 py-6" role="status">{text}...</p>
}

export function ErrorNote({ text }: { text: string }) {
  return text ? <p className="text-sm text-alarm py-2" role="alert">{text}</p> : null
}

export function Empty({ text, action }: { text: string; action?: ReactNode }) {
  return <div className="panel text-center text-sm text-slate-600 py-8">{text}{action && <div className="mt-3">{action}</div>}</div>
}

export function Field({ label, error, children }: { label: string; error?: string; children: ReactNode }) {
  return (
    <label className="block mb-3">
      <span className="label">{label}</span>
      {children}
      {error && <span className="text-xs text-alarm">{error}</span>}
    </label>
  )
}

export const TextInput = (p: InputHTMLAttributes<HTMLInputElement>) => <input {...p} className={`input ${p.className ?? ''}`} />

export function Select({ children, ...p }: SelectHTMLAttributes<HTMLSelectElement>) {
  return <select {...p} className={`input ${p.className ?? ''}`}>{children}</select>
}

export function Badge({ tone, children }: { tone: 'ok' | 'warn' | 'bad' | 'info' | 'now'; children: ReactNode }) {
  const c = { ok: 'bg-moss/10 text-moss', warn: 'bg-marker/25 text-ink', bad: 'bg-alarm/10 text-alarm', info: 'bg-slate-100 text-slate-700', now: 'bg-marker text-ink' }[tone]
  return <span className={`inline-block px-2 py-0.5 rounded text-xs font-semibold ${c}`}>{children}</span>
}

export function Stat({ label, value, sub }: { label: string; value: ReactNode; sub?: string }) {
  return (
    <div className="panel">
      <p className="text-sm text-slate-600">{label}</p>
      <p className="text-2xl font-bold mt-1">{value}</p>
      {sub && <p className="text-xs text-slate-500 mt-1">{sub}</p>}
    </div>
  )
}

export interface Column<T> { head: string; cell: (row: T) => ReactNode }

export function Table<T>({ rows, cols, empty = 'Nothing here yet' }: { rows: T[]; cols: Column<T>[]; empty?: string }) {
  if (rows.length === 0) return <Empty text={empty} />
  return (
    <div className="overflow-x-auto bg-white border border-slate-200 rounded">
      <table className="w-full min-w-[560px]">
        <thead><tr>{cols.map((c) => <th key={c.head} className="th">{c.head}</th>)}</tr></thead>
        <tbody>{rows.map((r, i) => <tr key={i}>{cols.map((c) => <td key={c.head} className="td">{c.cell(r)}</td>)}</tr>)}</tbody>
      </table>
    </div>
  )
}

export function Pager({ page, pages, onChange }: { page: number; pages: number; onChange: (p: number) => void }) {
  if (pages <= 1) return null
  return (
    <div className="flex items-center gap-3 mt-3 text-sm">
      <button className="btn-ghost" disabled={page === 0} onClick={() => onChange(page - 1)}>Previous</button>
      <span>Page {page + 1} of {pages}</span>
      <button className="btn-ghost" disabled={page + 1 >= pages} onClick={() => onChange(page + 1)}>Next</button>
    </div>
  )
}
