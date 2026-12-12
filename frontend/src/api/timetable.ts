import { api } from './client'
import { NowNext, Slot } from '../types'

export const weekTimetable = (classId: string) => api.get<Slot[]>(`/timetables/class/${classId}`).then((r) => r.data)
export const nowNext = (classId: string) => api.get<NowNext>(`/timetables/class/${classId}/now`).then((r) => r.data)
export const saveSlot = (b: object) => api.put<Slot>('/timetables/entries', b)
export const deleteSlot = (id: string) => api.delete(`/timetables/entries/${id}`)
export const myTeaching = () => api.get<Slot[]>('/timetables/me').then((r) => r.data)
