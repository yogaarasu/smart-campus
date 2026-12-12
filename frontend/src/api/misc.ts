import { api } from './client'
import { Announcement, BusPass, Leave, Notice } from '../types'

export const listAnnouncements = () => api.get<Announcement[]>('/announcements').then((r) => r.data)
export const createAnnouncement = (b: object) => api.post('/announcements', b)

export const listNotices = () => api.get<{ content: Notice[] }>('/notifications').then((r) => r.data.content)
export const unreadCount = () => api.get<{ unread: number }>('/notifications/unread-count').then((r) => r.data.unread)
export const markRead = (id: string) => api.post(`/notifications/${id}/read`)

export const listLeaves = () => api.get<Leave[]>('/leaves').then((r) => r.data)
export const applyLeave = (b: object) => api.post('/leaves', b)
export const decideLeave = (id: string, approve: boolean) => api.post(`/leaves/${id}/decision`, { approve })

export const listPasses = () => api.get<BusPass[]>('/bus-passes').then((r) => r.data)
export const requestPass = (b: object) => api.post('/bus-passes', b)
export const decidePass = (id: string, approve: boolean, validTill?: string) => api.post(`/bus-passes/${id}/decision`, { approve, validTill: validTill || null })

export const issueIdCard = (studentId: string) => api.post(`/id-cards/student/${studentId}`)
export const verify = (kind: 'id' | 'pass', token: string) => api.get(`/public/verify/${kind}/${token}`).then((r) => r.data)
