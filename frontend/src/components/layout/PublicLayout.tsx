import { Link, NavLink, Outlet, useLocation } from 'react-router'

import { useAuth } from '../../auth/useAuth'

export function Wordmark() {
  return (
    <Link to="/" className="group flex items-center gap-2.5" aria-label="Planilla, inicio">
      <span className="relative grid size-7 place-items-center border-2 border-ink">
        <span className="size-2 rounded-full bg-accent transition-transform duration-300 group-hover:scale-150" />
      </span>
      <span className="font-display text-2xl font-black uppercase tracking-tight">Planilla</span>
    </Link>
  )
}

export function PublicLayout() {
  const { status } = useAuth()
  const location = useLocation()
  return (
    <div className="flex min-h-dvh flex-col">
      <header className="mx-auto flex w-full max-w-7xl items-center justify-between gap-4 px-4 py-5 sm:px-8">
        <Wordmark />
        <nav className="flex items-center gap-6 font-mono text-xs uppercase tracking-[0.14em]">
          <NavLink to="/" end className="link-sweep hidden sm:inline">
            Torneos
          </NavLink>
          {status === 'authenticated' ? (
            <Link to="/admin" className="border border-ink px-3 py-1.5 transition-colors hover:bg-ink hover:text-paper">
              Mi panel →
            </Link>
          ) : (
            <Link to="/login" className="border border-ink px-3 py-1.5 transition-colors hover:bg-ink hover:text-paper">
              Organizadores
            </Link>
          )}
        </nav>
      </header>
      <main key={location.pathname} className="mx-auto w-full max-w-7xl flex-1 animate-rise px-4 pb-24 sm:px-8">
        <Outlet />
      </main>
      <footer className="border-t border-ink/15">
        <div className="mx-auto flex max-w-7xl flex-wrap justify-between gap-2 px-4 py-6 sm:px-8">
          <span className="label">Planilla · torneos de barrio</span>
          <span className="label">Banquitas · Micro · Fútbol 5 / 7 / 11</span>
        </div>
      </footer>
    </div>
  )
}
