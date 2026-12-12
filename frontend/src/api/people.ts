import { api } from './client'
import { Page, Staff, Student, Subject, SubjectAssignment } from '../types'

export const listStaff = (departmentId: string) => api.get<Staff[]>('/staff', { params: { departmentId } }).then((r) => r.data)
export const createStaff = (b: object) => api.post('/staff', b)
export const uploadSignature = (file: File) => { const f = new FormData(); f.append('file', file); return api.post('/staff/me/signature', f) }

export const listStudents = (params: object) => api.get<Page<Student>>('/students', { params }).then((r) => r.data)
export const myStudent = () => api.get<Student>('/students/me').then((r) => r.data)
export const createStudent = (b: object) => api.post('/students', b)
export const updateStudent = (id: string, b: object) => api.put(`/students/${id}`, b)
export const uploadStudentFile = (id: string, kind: 'photo' | 'signature', file: File) => {
  const f = new FormData(); f.append('file', file)
  return api.post(`/students/${id}/${kind}`, f)
}
export const importStudents = (classId: string, file: File) => {
  const f = new FormData(); f.append('classId', classId); f.append('file', file)
  return api.post<{ created: number; errors: string[] }>('/import/students', f).then((r) => r.data)
}

export const listSubjects = (departmentId: string) => api.get<Subject[]>('/subjects', { params: { departmentId } }).then((r) => r.data)
export const createSubject = (b: object) => api.post('/subjects', b)
export const assignSubject = (b: object) => api.post('/subject-assignments', b)
export const listAssignments = (classId: string) => api.get<SubjectAssignment[]>('/subject-assignments', { params: { classId } }).then((r) => r.data)

/** Image files require the auth header, so load them as blob URLs. */
export const fileUrl = async (name?: string) => {
  if (!name) return ''
  const r = await api.get(`/files/${name}`, { responseType: 'blob' })
  return URL.createObjectURL(r.data)
}
