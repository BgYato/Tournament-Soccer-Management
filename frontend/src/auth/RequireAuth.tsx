import type { ReactNode } from 'react'
import { Navigate, useLocation } from 'react-router'

import type { Role } from '../lib/types'
import { useAuth } from './useAuth'
import { PageLoader } from '../components/ui/Feedback'

export function RequireAuth({ children, role }: { children: ReactNode; role?: Role }) {
  const { status, user } = useAuth()
  const location = useLocation()

  if (status === 'loading') return <PageLoader />
  if (status === 'anonymous') return <Navigate to="/login" replace state={{ from: location.pathname }} />
  if (role && user?.role !== role) return <Navigate to="/admin" replace />
  return <>{children}</>
}
