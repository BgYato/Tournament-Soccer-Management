import { NavLink, Outlet, useLocation, useNavigate } from 'react-router'

import { useAuth } from '../../auth/useAuth'
import { ROLE_LABEL } from '../../lib/labels'
import { Wordmark } from './PublicLayout'

const linkClass = ({ isActive }: { isActive: boolean }) =>
  `flex items-center gap-3 border-l-2 py-2 pl-3 font-mono text-xs uppercase tracking-[0.14em] transition-colors ${
    isActive ? 'border-accent text-ink' : 'border-transparent text-ink/55 hover:border-ink/30 hover:text-ink'
  }`

export function AdminLayout() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()

  async function onLogout() {
    // Leave the protected area first, otherwise RequireAuth would bounce to /login.
    navigate('/', { replace: true })
    await logout()
  }

  return (
    <div className="lg:grid lg:min-h-dvh lg:grid-cols-[15rem_1fr]">
      <aside className="flex flex-col gap-6 border-b border-ink/15 px-4 py-5 sm:px-8 lg:sticky lg:top-0 lg:h-dvh lg:self-start lg:border-r lg:border-b-0 lg:px-6 lg:py-8">
        <Wordmark />
        <nav className="flex gap-4 overflow-x-auto lg:flex-col lg:gap-1">
          <NavLink to="/admin" end className={linkClass}>Torneos</NavLink>
          {user?.role === 'SUPERADMIN' && <NavLink to="/admin/usuarios" className={linkClass}>Usuarios</NavLink>}
          <NavLink to="/" className={linkClass}>Sitio público ↗</NavLink>
        </nav>
        <div className="mt-auto hidden border-t border-ink/15 pt-4 lg:block">
          <p className="font-medium leading-tight">{user?.name}</p>
          <p className="label mt-1">{user && ROLE_LABEL[user.role]}</p>
          <button onClick={onLogout} className="link-sweep mt-4 font-mono text-xs uppercase tracking-[0.14em] text-ink/60 hover:text-ink">
            Cerrar sesión
          </button>
        </div>
        <button onClick={onLogout} className="self-start font-mono text-xs uppercase tracking-[0.14em] text-ink/60 lg:hidden">
          Cerrar sesión ({user?.name})
        </button>
      </aside>
      <main key={location.pathname} className="min-w-0 animate-rise px-4 pt-8 pb-24 sm:px-8 lg:px-12 lg:pt-12">
        <Outlet />
      </main>
    </div>
  )
}
