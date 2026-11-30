import { Link, useParams } from 'react-router'

import { EmptyState, ErrorNote, PageLoader } from '../../components/ui/Feedback'
import { TeamBadge } from '../../components/ui/TeamBadge'
import { POSITION_LABEL, pad } from '../../lib/labels'
import { usePublicTeam, usePublicTournament } from '../../lib/queries'

export function TeamPage() {
  const { slug = '', teamId = '' } = useParams()
  const tournament = usePublicTournament(slug)
  const team = usePublicTeam(slug, Number(teamId))

  if (team.isLoading) return <PageLoader />
  if (team.error || !team.data) return <div className="pt-16"><ErrorNote error={team.error} /></div>

  const t = team.data
  return (
    <>
      <nav className="label pt-6">
        <Link to="/" className="link-sweep">Torneos</Link> /{' '}
        <Link to={`/t/${slug}`} className="link-sweep">{tournament.data?.name ?? slug}</Link> / equipo
      </nav>

      <header className="flex flex-wrap items-end gap-6 border-b-2 border-ink pt-8 pb-6">
        <TeamBadge shortName={t.shortName} color={t.color} size="lg" />
        <div className="flex-1">
          <p className="label">Planilla de jugadores</p>
          <h1 className="mt-2 font-display text-giant font-black uppercase">{t.name}</h1>
        </div>
        <div className="text-right">
          <span className="block font-display text-6xl font-black leading-none">{pad(t.playerCount)}</span>
          <span className="label">en nómina</span>
        </div>
      </header>

      <div className="mt-10 grid grid-cols-12 gap-x-6">
        <aside className="col-span-12 mb-8 lg:col-span-3">
          <dl className="space-y-4">
            <div>
              <dt className="label">Delegado</dt>
              <dd className="font-medium">{t.delegateName ?? '—'}</dd>
            </div>
            <div>
              <dt className="label">Torneo</dt>
              <dd className="font-medium">{tournament.data?.name ?? '—'}</dd>
            </div>
          </dl>
        </aside>

        <div className="col-span-12 lg:col-span-9">
          {t.players?.length === 0 ? (
            <EmptyState title="Nómina vacía">Este equipo todavía no registra jugadores.</EmptyState>
          ) : (
            <table className="w-full border-collapse">
              <thead>
                <tr className="border-b-2 border-ink text-left">
                  <th className="label w-20 py-2 font-normal">Nº</th>
                  <th className="label py-2 font-normal">Jugador</th>
                  <th className="label py-2 text-right font-normal">Posición</th>
                </tr>
              </thead>
              <tbody>
                {t.players?.map((p) => (
                  <tr key={p.id} className="group border-b border-ink/15 transition-colors hover:bg-ink/[0.03]">
                    <td className="py-3 font-display text-4xl font-black leading-none transition-colors group-hover:text-accent">
                      {p.shirtNumber}
                    </td>
                    <td className="py-3">
                      <span className="font-display text-2xl font-bold uppercase">{p.lastName}</span>{' '}
                      <span className="text-ink/70">{p.firstName}</span>
                    </td>
                    <td className="py-3 text-right font-mono text-xs uppercase text-ink/60">
                      {p.position ? POSITION_LABEL[p.position] : '—'}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </div>
    </>
  )
}
