import { api } from './client'
import { AttRecord, PeriodOverview, Permission, Summary } from '../types'

export const grantPermission = (b: object) => api.post('/attendance/permissions', b)
export const revokePermission = (id: string) => api.delete(`/attendance/permissions/${id}`)
export const classPermissions = (classId: string) => api.get<Permission[]>(`/attendance/permissions/class/${classId}`).then((r) => r.data)
export const myPermissions = () => api.get<Permission[]>('/attendance/permissions/me').then((r) => r.data)
export const markAttendance = (b: object) => api.post<{ saved: number }>('/attendance/mark', b).then((r) => r.data)
export const correctRecord = (id: string, b: object) => api.put(`/attendance/records/${id}`, b)
export const dayOverview = (classId: string, date: string) => api.get<PeriodOverview[]>(`/attendance/class/${classId}/day`, { params: { date } }).then((r) => r.data)
export const periodRecords = (classId: string, date: string, period: number) => api.get<AttRecord[]>(`/attendance/class/${classId}/period`, { params: { date, period } }).then((r) => r.data)
export const monthly = (classId: string, month: string) => api.get<Summary[]>(`/attendance/class/${classId}/monthly`, { params: { month } }).then((r) => r.data)
export const studentSummary = (id: string, from: string, to: string) => api.get<Summary>(`/attendance/student/${id}/summary`, { params: { from, to } }).then((r) => r.data)
export const studentRecords = (id: string, from: string, to: string) => api.get<AttRecord[]>(`/attendance/student/${id}/records`, { params: { from, to } }).then((r) => r.data)
