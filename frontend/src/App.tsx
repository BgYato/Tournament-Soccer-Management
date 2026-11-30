import { Link, Route, Routes } from 'react-router'

import { RequireAuth } from './auth/RequireAuth'
import { AdminLayout } from './components/layout/AdminLayout'
import { PublicLayout } from './components/layout/PublicLayout'
import { DashboardPage } from './features/admin/DashboardPage'
import { TeamAdminPage } from './features/admin/TeamAdminPage'
import { TournamentAdminPage } from './features/admin/TournamentAdminPage'
import { UsersPage } from './features/admin/UsersPage'
import { LoginPage } from './features/auth/LoginPage'
import { HomePage } from './features/public/HomePage'
import { TeamPage } from './features/public/TeamPage'
import { TournamentPage } from './features/public/TournamentPage'

export default function App() {
  return (
    <Routes>
      <Route element={<PublicLayout />}>
        <Route index element={<HomePage />} />
        <Route path="t/:slug" element={<TournamentPage />} />
        <Route path="t/:slug/equipos/:teamId" element={<TeamPage />} />
        <Route path="*" element={<NotFound />} />
      </Route>
      <Route path="login" element={<LoginPage />} />
      <Route
        path="admin"
        element={
          <RequireAuth>
            <AdminLayout />
          </RequireAuth>
        }
      >
        <Route index element={<DashboardPage />} />
        <Route path="torneos/:tournamentId" element={<TournamentAdminPage />} />
        <Route path="torneos/:tournamentId/equipos/:teamId" element={<TeamAdminPage />} />
        <Route
          path="usuarios"
          element={
            <RequireAuth role="SUPERADMIN">
              <UsersPage />
            </RequireAuth>
          }
        />
      </Route>
    </Routes>
  )
}

function NotFound() {
  return (
    <div className="pt-20">
      <p className="label">Error 404</p>
      <h1 className="font-display text-mega font-black uppercase">
        Fuera de<br />lugar<span className="text-accent">.</span>
      </h1>
      <Link to="/" className="link-sweep mt-8 inline-block font-mono text-sm">← Volver a los torneos</Link>
    </div>
  )
}
