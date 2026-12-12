import { createContext, ReactNode, useContext, useEffect, useState } from 'react'
import { UserView } from '../types'
import * as authApi from '../api/auth'
import { tokenStore } from '../api/client'

interface AuthState { user: UserView | null; loading: boolean; signIn: (u: string, p: string) => Promise<void>; signOut: () => void }
const Ctx = createContext<AuthState>(null as unknown as AuthState)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<UserView | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    if (!tokenStore.get()) { setLoading(false); return }
    authApi.me().then(setUser).catch(() => tokenStore.clear()).finally(() => setLoading(false))
  }, [])

  const signIn = async (u: string, p: string) => {
    const res = await authApi.login(u, p)
    tokenStore.set(res.token)
    setUser(res.user)
  }
  const signOut = () => { tokenStore.clear(); setUser(null) }

  return <Ctx.Provider value={{ user, loading, signIn, signOut }}>{children}</Ctx.Provider>
}
export const useAuth = () => useContext(Ctx)
