import { Role } from '../types'

export interface NavItem { to: string; label: string; roles: Role[] }

export const NAV: NavItem[] = [
  { to: '/', label: 'Dashboard', roles: ['PRINCIPAL', 'HOD', 'TUTOR', 'SUBJECT_STAFF', 'STUDENT'] },
  { to: '/departments', label: 'Departments', roles: ['PRINCIPAL'] },
  { to: '/structure', label: 'Programmes and classes', roles: ['HOD'] },
  { to: '/staff', label: 'Faculty', roles: ['HOD'] },
  { to: '/subjects', label: 'Subjects', roles: ['HOD', 'TUTOR'] },
  { to: '/students', label: 'Students', roles: ['HOD', 'TUTOR'] },
  { to: '/timetable', label: 'Timetable', roles: ['HOD', 'TUTOR', 'STUDENT'] },
  { to: '/live', label: 'Live class status', roles: ['STUDENT'] },
  { to: '/class-updates', label: 'Post class update', roles: ['HOD', 'TUTOR', 'SUBJECT_STAFF'] },
  { to: '/attendance/mark', label: 'Mark attendance', roles: ['HOD', 'TUTOR', 'SUBJECT_STAFF'] },
  { to: '/attendance/permissions', label: 'Attendance permissions', roles: ['HOD', 'TUTOR'] },
  { to: '/attendance/monitor', label: 'Attendance monitor', roles: ['HOD', 'TUTOR'] },
  { to: '/attendance/me', label: 'My attendance', roles: ['STUDENT'] },
  { to: '/exams', label: 'Examinations', roles: ['HOD', 'TUTOR', 'SUBJECT_STAFF'] },
  { to: '/results', label: 'My results', roles: ['STUDENT'] },
  { to: '/id-card', label: 'ID card', roles: ['STUDENT'] },
  { to: '/bus-pass', label: 'Bus pass', roles: ['STUDENT', 'HOD', 'PRINCIPAL'] },
  { to: '/leaves', label: 'Leave', roles: ['HOD', 'TUTOR', 'SUBJECT_STAFF', 'STUDENT', 'PRINCIPAL'] },
  { to: '/password-resets', label: 'Password resets', roles: ['PRINCIPAL', 'HOD', 'TUTOR'] },
  { to: '/announcements', label: 'Announcements', roles: ['PRINCIPAL', 'HOD', 'TUTOR', 'SUBJECT_STAFF', 'STUDENT'] },
  { to: '/notifications', label: 'Notifications', roles: ['PRINCIPAL', 'HOD', 'TUTOR', 'SUBJECT_STAFF', 'STUDENT'] },
  { to: '/profile', label: 'Profile and password', roles: ['PRINCIPAL', 'HOD', 'TUTOR', 'SUBJECT_STAFF', 'STUDENT'] },
]
