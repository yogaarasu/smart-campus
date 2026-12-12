import { FormEvent, useState } from 'react'
import { myResults, raiseQuery } from '../api/exams'
import { useAction } from '../hooks/useAction'
import { useAsync } from '../hooks/useAsync'
import { Modal } from '../components/Modal'
import { Badge, Column, Field, Loading, PageHeader, Stat, Table, TextInput } from '../components/ui'
import { ResultRow } from '../types'

export default function ResultsPage() {
  const { data, loading } = useAsync(myResults, [])
  const { busy, run } = useAction()
  const [row, setRow] = useState<ResultRow | null>(null)
  const [q, setQ] = useState({ message: '', claimedInternal: 0, claimedExternal: 0 })
  const send = async (e: FormEvent) => { e.preventDefault(); if (await run(() => raiseQuery({ examId: row!.examId, ...q }), 'Query sent to your tutor')) setRow(null) }
  if (loading) return <Loading />
  const cols: Column<ResultRow>[] = [
    { head: 'Sem', cell: (r) => r.semester }, { head: 'Subject', cell: (r) => `${r.subjectCode} ${r.subjectName}` },
    { head: 'Internal', cell: (r) => `${r.internal}/${r.internalMax}` }, { head: 'External', cell: (r) => `${r.external}/${r.externalMax}` },
    { head: 'Total', cell: (r) => `${r.total}/${r.totalMax}` }, { head: '%', cell: (r) => r.percentage }, { head: 'Grade', cell: (r) => r.grade },
    { head: 'Result', cell: (r) => <Badge tone={r.passed ? 'ok' : 'bad'}>{r.passed ? 'Pass' : 'Arrear'}</Badge> },
    { head: '', cell: (r) => <button className="btn-ghost" onClick={() => setRow(r)}>Raise a query</button> },
  ]
  return (
    <>
      <PageHeader title="My results" hint="Only published results appear here." />
      <div className="grid grid-cols-2 gap-3 mb-4 max-w-md"><Stat label="Overall percentage" value={`${data?.overallPercentage ?? 0}%`} /><Stat label="Arrears" value={data?.arrears ?? 0} /></div>
      <Table rows={data?.rows ?? []} cols={cols} empty="No results have been published yet." />
      {row && (
        <Modal title={`Query on ${row.subjectCode}`} onClose={() => setRow(null)}>
          <p className="text-xs text-slate-600 mb-3">This goes to your tutor for verification. It does not change your official marks.</p>
          <form onSubmit={send}>
            <Field label="What looks wrong?"><TextInput value={q.message} onChange={(e) => setQ({ ...q, message: e.target.value })} required maxLength={500} /></Field>
            <div className="grid grid-cols-2 gap-3">
              <Field label="Internal marks you expected"><TextInput type="number" min={0} value={q.claimedInternal} onChange={(e) => setQ({ ...q, claimedInternal: +e.target.value })} /></Field>
              <Field label="External marks you expected"><TextInput type="number" min={0} value={q.claimedExternal} onChange={(e) => setQ({ ...q, claimedExternal: +e.target.value })} /></Field>
            </div>
            <button className="btn" disabled={busy}>Send query</button>
          </form>
        </Modal>
      )}
    </>
  )
}
