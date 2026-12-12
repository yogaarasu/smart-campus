import { api } from './client'
import { ClassRoom, Department, Programme, Session } from '../types'

export const listDepartments = () => api.get<Department[]>('/departments').then((r) => r.data)
export const createDepartment = (b: { name: string; code: string }) => api.post<Department>('/departments', b)
export const assignHod = (deptId: string, b: object) => api.post(`/departments/${deptId}/hod`, b)
export const listProgrammes = (departmentId: string) => api.get<Programme[]>('/programmes', { params: { departmentId } }).then((r) => r.data)
export const createProgramme = (b: object) => api.post('/programmes', b)
export const listSessions = () => api.get<Session[]>('/sessions').then((r) => r.data)
export const createSession = (b: object) => api.post('/sessions', b)
export const listClasses = (departmentId?: string) => api.get<ClassRoom[]>('/classes', { params: { departmentId } }).then((r) => r.data)
export const createClass = (b: object) => api.post('/classes', b)
export const assignTutor = (classId: string, tutorUserId: string) => api.put(`/classes/${classId}/tutor`, { tutorUserId })
export const collegeReport = () => api.get('/reports/college').then((r) => r.data as any[])
export const departmentReport = (id: string) => api.get(`/reports/department/${id}`).then((r) => r.data as any[])
