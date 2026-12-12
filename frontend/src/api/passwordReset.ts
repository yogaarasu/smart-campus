import { api } from './client'
import { Role } from '../types'

export interface ResetView { id: string; username: string; fullName: string; role: Role; createdAt: string }
export interface ResetCode { username: string; code: string; validMinutes: number }

export const forgotPassword = (username: string, identifier: string) => api.post<{ message: string }>('/auth/forgot-password', { username, identifier }).then((r) => r.data)
export const resetPassword = (username: string, code: string, newPassword: string) => api.post('/auth/reset-password', { username, code, newPassword })
export const pendingResets = () => api.get<ResetView[]>('/password-resets').then((r) => r.data)
export const decideReset = (id: string, approve: boolean) => api.post<ResetCode & { rejected?: boolean }>(`/password-resets/${id}/decision`, { approve }).then((r) => r.data)
export const issueResetCode = (username: string) => api.post<ResetCode>('/password-resets/issue', { username }).then((r) => r.data)
