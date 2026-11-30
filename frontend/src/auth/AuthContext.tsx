import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react'
import { useQueryClient } from '@tanstack/react-query'

import { api, onSessionChange, refreshSession, setSession } from '../lib/api'
import type { AuthResponse, User } from '../lib/types'
import { AuthContext, type AuthStatus } from './context'

export function AuthProvider({ children }: { children: ReactNode }) {
  const queryClient = useQueryClient()
  const [status, setStatus] = useState<AuthStatus>('loading')
  const [user, setUser] = useState<User | null>(null)

  useEffect(() => {
    const unsubscribe = onSessionChange((auth) => {
      setUser(auth?.user ?? null)
      setStatus(auth ? 'authenticated' : 'anonymous')
    })
    // Restore the session from the refresh cookie on page load.
    void refreshSession()
    return unsubscribe
  }, [])

  const login = useCallback(async (email: string, password: string) => {
    const auth = await api<AuthResponse>('/api/auth/login', { method: 'POST', body: { email, password } })
    setSession(auth)
    return auth.user
  }, [])

  const logout = useCallback(async () => {
    await api<void>('/api/auth/logout', { method: 'POST' }).catch(() => undefined)
    setSession(null)
    queryClient.clear()
  }, [queryClient])

  const value = useMemo(() => ({ status, user, login, logout }), [status, user, login, logout])
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
