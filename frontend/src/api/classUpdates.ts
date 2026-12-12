import { api } from './client'
import { ClassUpdate } from '../types'

export const postUpdate = (b: object) => api.post<ClassUpdate>('/class-updates', b).then((r) => r.data)
export const todayUpdates = (classId: string) => api.get<ClassUpdate[]>(`/class-updates/class/${classId}/today`).then((r) => r.data)
