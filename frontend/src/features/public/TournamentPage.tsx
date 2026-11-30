import { Link, useParams } from 'react-router'

import { EmptyState, ErrorNote, PageLoader } from '../../components/ui/Feedback'
import { SectionHeading } from '../../components/ui/SectionHeading'
import { StatusStamp } from '../../components/ui/StatusStamp'
import { TeamBadge } from '../../components/ui/TeamBadge'
import { FORMAT_LABEL, MODALITY_LABEL, formatDate, pad } from '../../lib/labels'
import { usePublicTeams, usePublicTournament } from '../../lib/queries'

export function TournamentPage() {
  const { slug = '' } = useParams()
  const tournament = usePublicTournament(slug)
  const teams = usePublicTeams(slug)

  if (tournament.isLoading) return <PageLoader />
  if (tournament.error || !tournament.data)
    return (
      <div className="pt-16">
        <ErrorNote error={tournament.error} />
        <Link to="/" className="link-sweep mt-6 inline-block font-mono text-sm">← Volver a los torneos</Link>
      </div>
    )

  const t = tournament.data
  const players = teams.data?.reduce((sum, team) => sum + team.playerCount, 0) ?? 0

  return (
    <>
      <nav className="label pt-6">
        <Link to="/" className="link-sweep">Torneos</Link> / {t.slug}
      </nav>

      <header className="grid grid-cols-12 gap-x-6 border-b-2 border-ink pt-8 pb-8">
        <div className="col-span-12 lg:col-span-8">
          <StatusStamp status={t.status} animate />
          <h1 className="mt-4 font-display text-giant font-black uppercase">{t.name}</h1>
        </div>
        {/* Match-sheet header box */}
        <dl className="col-span-12 mt-8 grid grid-cols-2 self-end border border-ink lg:col-span-4 lg:mt-0">
          {[
            ['Modalidad', MODALITY_LABEL[t.modality]],
            ['Formato', FORMAT_LABEL[t.format]],
            ['Sede', t.venue ?? 'Por confirmar'],
            ['Inicio', formatDate(t.startDate)],
            ['Organiza', t.organizerName],
            ['Equipos / jugadores', `${pad(teams.data?.length ?? 0)} / ${pad(players, 3)}`],
          ].map(([k, v], i) => (
            <div key={k} className={`p-3 ${i % 2 === 0 ? 'border-r' : ''} ${i < 4 ? 'border-b' : ''} border-ink/20`}>
              <dt className="label">{k}</dt>
              <dd className="mt-0.5 text-sm font-medium">{v}</dd>
            </div>
          ))}
        </dl>
      </header>

      <section className="mt-14 grid grid-cols-12 gap-x-6 gap-y-10">
        <div className="col-span-12 lg:col-span-8">
          <SectionHeading index="01" title="Equipos inscritos" aside={<span className="label">{pad(teams.data?.length ?? 0)} equipos</span>} />
          <ErrorNote error={teams.error} />
          {teams.data?.length === 0 && (
            <div className="mt-6">
              <EmptyState title="Inscripciones abiertas">Aún no hay equipos inscritos en este torneo.</EmptyState>
            </div>
          )}
          <ul className="mt-2">
            {teams.data?.map((team) => (
              <li key={team.id}>
                <Link
                  to={`/t/${t.slug}/equipos/${team.id}`}
                  className="group flex items-center gap-5 border-b border-ink/15 py-4 transition-colors hover:bg-ink/[0.03]"
                >
                  <TeamBadge shortName={team.shortName} color={team.color} />
                  <span className="flex-1">
                    <span className="block font-display text-2xl font-bold uppercase leading-none transition-transform duration-300 group-hover:translate-x-1">
                      {team.name}
                    </span>
                    {team.delegateName && (
                      <span className="font-mono text-xs text-ink/50">Delegado: {team.delegateName}</span>
                    )}
                  </span>
                  <span className="text-right">
                    <span className="block font-display text-3xl font-black leading-none">{pad(team.playerCount)}</span>
                    <span className="label">jugadores</span>
                  </span>
                </Link>
              </li>
            ))}
          </ul>
        </div>

        <aside className="col-span-12 lg:col-span-4">
          <div className="border border-ink/20 p-5 lg:sticky lg:top-8">
            <p className="label">02 — Próximamente</p>
            <p className="mt-2 font-display text-3xl font-black uppercase leading-none">Fixture y tabla</p>
            <p className="mt-4 text-sm text-ink/65">
              El calendario de partidos, la tabla de posiciones y los goleadores se publicarán aquí cuando el
              organizador arme las jornadas.
            </p>
          </div>
        </aside>
      </section>
    </>
  )
}
