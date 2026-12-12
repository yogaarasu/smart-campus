import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { departmentReport } from '../../api/org'
import { useAuth } from '../../context/AuthContext'
import { useAsync } from '../../hooks/useAsync'
import { Column, ErrorNote, Loading, PageHeader, Stat, Table } from '../../components/ui'

export default function HodDashboard() {
  const { user } = useAuth()
  const { data, loading, error } = useAsync(() => departmentReport(user!.departmentId!), [])
  if (loading) return <Loading />
  const rows = data ?? []
  const cols: Column<any>[] = [
    { head: 'Class', cell: (r) => r.name }, { head: 'Tutor', cell: (r) => r.tutorName },
    { head: 'Students', cell: (r) => r.students }, { head: 'Attendance this month', cell: (r) => `${r.avgAttendance}%` },
  ]
  return (
    <>
      <PageHeader title="Department overview" hint="Classes, tutors and this month's attendance." />
      <ErrorNote text={error} />
      <div className="grid grid-cols-2 md:grid-cols-3 gap-3 mb-4">
        <Stat label="Classes" value={rows.length} />
        <Stat label="Students" value={rows.reduce((a, r) => a + r.students, 0)} />
        <Stat label="Classes without a tutor" value={rows.filter((r) => r.tutorName === 'Not assigned').length} />
      </div>
      <div className="panel h-72 mb-4">
        <ResponsiveContainer><BarChart data={rows}><CartesianGrid strokeDasharray="3 3" /><XAxis dataKey="name" hide /><YAxis domain={[0, 100]} /><Tooltip />
          <Bar dataKey="avgAttendance" name="Attendance %" fill="#0F8B8D" /></BarChart></ResponsiveContainer>
      </div>
      <Table rows={rows} cols={cols} empty="No classes yet. Create a programme and a class under Programmes and classes." />
    </>
  )
}
