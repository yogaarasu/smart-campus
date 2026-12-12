import { api } from './client'
import { UserView } from '../types'

export const login = (username: string, password: string) =>
  api.post<{ token: string; user: UserView }>('/auth/login', { username, password }).then((r) => r.data)
export const me = () => api.get<UserView>('/auth/me').then((r) => r.data)
export const changePassword = (currentPassword: string, newPassword: string) =>
  api.post('/auth/change-password', { currentPassword, newPassword })
