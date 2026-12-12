import { Bar, BarChart, CartesianGrid, Legend, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { collegeReport } from '../../api/org'
import { useAsync } from '../../hooks/useAsync'
import { ErrorNote, Loading, PageHeader, Stat } from '../../components/ui'

export default function PrincipalDashboard() {
  const { data, loading, error } = useAsync(collegeReport, [])
  if (loading) return <Loading />
  const rows = data ?? []
  const sum = (k: string) => rows.reduce((a, r) => a + r[k], 0)
  return (
    <>
      <PageHeader title="College overview" hint="Strength across every department." />
      <ErrorNote text={error} />
      <div className="grid grid-cols-2 md:grid-cols-4 gap-3 mb-4">
        <Stat label="Departments" value={rows.length} />
        <Stat label="Students" value={sum('students')} />
        <Stat label="Faculty" value={sum('staff')} />
        <Stat label="Classes" value={sum('classes')} />
      </div>
      <div className="panel h-80">
        <ResponsiveContainer>
          <BarChart data={rows}>
            <CartesianGrid strokeDasharray="3 3" /><XAxis dataKey="code" /><YAxis allowDecimals={false} /><Tooltip /><Legend />
            <Bar dataKey="students" name="Students" fill="#0F8B8D" /><Bar dataKey="staff" name="Faculty" fill="#17233B" />
          </BarChart>
        </ResponsiveContainer>
      </div>
    </>
  )
}
