import { api } from './client'
import { Exam, Mark, ResultSummary } from '../types'

export const createExam = (b: object) => api.post<Exam>('/exams', b)
export const listExams = (classId: string) => api.get<Exam[]>('/exams', { params: { classId } }).then((r) => r.data)
export const examsForMe = () => api.get<Exam[]>('/exams/assigned-to-me').then((r) => r.data)
export const listMarks = (id: string) => api.get<Mark[]>(`/exams/${id}/marks`).then((r) => r.data)
export const saveMarks = (id: string, marks: object[]) => api.put(`/exams/${id}/marks`, { marks })
export const workflow = (id: string, step: 'submit' | 'review' | 'publish') => api.post(`/exams/${id}/${step}`)
export const myResults = () => api.get<ResultSummary>('/results/me').then((r) => r.data)
export const raiseQuery = (b: object) => api.post('/results/requests', b)
export const examRequests = (id: string) => api.get<any[]>(`/exams/${id}/requests`).then((r) => r.data)
export const reviewRequest = (id: string, b: object) => api.put(`/results/requests/${id}`, b)
