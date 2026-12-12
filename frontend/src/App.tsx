import { Navigate, Route, Routes } from 'react-router-dom'
import Layout from './components/Layout'
import ProtectedRoute from './components/ProtectedRoute'
import { useAuth } from './context/AuthContext'
import { NAV } from './utils/nav'
import LoginPage from './pages/LoginPage'
import DashboardPage from './pages/DashboardPage'
import DepartmentsPage from './pages/DepartmentsPage'
import StructurePage from './pages/StructurePage'
import StaffPage from './pages/StaffPage'
import SubjectsPage from './pages/SubjectsPage'
import StudentsPage from './pages/StudentsPage'
import TimetablePage from './pages/TimetablePage'
import LiveClassPage from './pages/LiveClassPage'
import ClassUpdatesPage from './pages/ClassUpdatesPage'
import AttendanceMarkPage from './pages/AttendanceMarkPage'
import AttendancePermissionsPage from './pages/AttendancePermissionsPage'
import AttendanceMonitorPage from './pages/AttendanceMonitorPage'
import MyAttendancePage from './pages/MyAttendancePage'
import ExamsPage from './pages/ExamsPage'
import ResultsPage from './pages/ResultsPage'
import IdCardPage from './pages/IdCardPage'
import BusPassPage from './pages/BusPassPage'
import LeavesPage from './pages/LeavesPage'
import AnnouncementsPage from './pages/AnnouncementsPage'
import NotificationsPage from './pages/NotificationsPage'
import ProfilePage from './pages/ProfilePage'
import VerifyPage from './pages/VerifyPage'
import ForgotPasswordPage from './pages/ForgotPasswordPage'
import ResetPasswordPage from './pages/ResetPasswordPage'
import ResetRequestsPage from './pages/ResetRequestsPage'

const PAGES: Record<string, JSX.Element> = {
  '/': <DashboardPage />, '/departments': <DepartmentsPage />, '/structure': <StructurePage />, '/staff': <StaffPage />,
  '/subjects': <SubjectsPage />, '/students': <StudentsPage />, '/timetable': <TimetablePage />, '/live': <LiveClassPage />,
  '/class-updates': <ClassUpdatesPage />, '/attendance/mark': <AttendanceMarkPage />, '/attendance/permissions': <AttendancePermissionsPage />,
  '/attendance/monitor': <AttendanceMonitorPage />, '/attendance/me': <MyAttendancePage />, '/exams': <ExamsPage />, '/results': <ResultsPage />,
  '/id-card': <IdCardPage />, '/bus-pass': <BusPassPage />, '/leaves': <LeavesPage />, '/announcements': <AnnouncementsPage />,
  '/notifications': <NotificationsPage />, '/password-resets': <ResetRequestsPage />, '/profile': <ProfilePage />,
}

export default function App() {
  const { user } = useAuth()
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route path="/forgot-password" element={<ForgotPasswordPage />} />
      <Route path="/reset-password" element={<ResetPasswordPage />} />
      <Route path="/verify/:kind/:token" element={<VerifyPage />} />
      <Route element={<ProtectedRoute />}>
        <Route element={<Layout />}>
          {/* Routes are generated from the same role table that builds the sidebar, so the two can never drift apart. */}
          {NAV.filter((n) => user && n.roles.includes(user.role)).map((n) => <Route key={n.to} path={n.to} element={PAGES[n.to]} />)}
          <Route path="*" element={<Navigate to="/" replace />} />
        </Route>
      </Route>
    </Routes>
  )
}
