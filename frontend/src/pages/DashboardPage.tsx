import { useAuth } from '../context/AuthContext'
import PrincipalDashboard from './dashboard/PrincipalDashboard'
import HodDashboard from './dashboard/HodDashboard'
import StaffDashboard from './dashboard/StaffDashboard'
import StudentDashboard from './dashboard/StudentDashboard'

export default function DashboardPage() {
  const { user } = useAuth()
  switch (user?.role) {
    case 'PRINCIPAL': return <PrincipalDashboard />
    case 'HOD': return <HodDashboard />
    case 'STUDENT': return <StudentDashboard />
    default: return <StaffDashboard />
  }
}
