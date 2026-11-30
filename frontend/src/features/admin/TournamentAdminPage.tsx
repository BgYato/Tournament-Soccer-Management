import { useState, type FormEvent } from 'react'
import { Link, useNavigate, useParams } from 'react-router'

import { useAuth } from '../../auth/useAuth'
import { Button } from '../../components/ui/Button'
import { EmptyState, ErrorNote, PageLoader } from '../../components/ui/Feedback'
import { SelectField, TextField } from '../../components/ui/Field'
import { SectionHeading } from '../../components/ui/SectionHeading'
import { TeamBadge } from '../../components/ui/TeamBadge'
import { fieldErrors } from '../../lib/errors'
import { FORMAT_LABEL, MODALITY_LABEL, STATUS_LABEL, STATUS_ORDER, pad } from '../../lib/labels'
import {
  useCreateTeam,
  useDeleteTeam,
  useDeleteTournament,
  useTeams,
  useTournament,
  useUpdateTournament,
} from '../../lib/queries'
import type { Tournament, TournamentStatus } from '../../lib/types'

const MODALITY_OPTIONS = Object.entries(MODALITY_LABEL).map(([value, label]) => ({ value, label }))
const FORMAT_OPTIONS = Object.entries(FORMAT_LABEL).map(([value, label]) => ({ value, label }))

export function TournamentAdminPage() {
  const id = Number(useParams().tournamentId)
  const { data: t, isLoading, error } = useTournament(id)

  if (isLoading) return <PageLoader />
  if (error || !t) return <ErrorNote error={error} />

  return (
    <>
      <nav className="label">
        <Link to="/admin" className="link-sweep">Torneos</Link> / {t.name}
      </nav>
      <header className="mt-4 flex flex-wrap items-end justify-between gap-4">
        <h1 className="min-w-0 font-display text-giant font-black uppercase break-words">{t.name}</h1>
        {t.status !== 'DRAFT' && (
          <Link to={`/t/${t.slug}`} className="link-sweep font-mono text-xs uppercase tracking-[0.14em]">
            Ver página pública ↗
          </Link>
        )}
      </header>

      <StatusStepper tournament={t} />

      <div className="mt-14 grid grid-cols-12 gap-x-6 xl:gap-x-10 gap-y-14">
        <div className="col-span-12 xl:col-span-7">
          <TeamsSection tournament={t} />
        </div>
        <div className="col-span-12 xl:col-span-5">
          <DetailsForm key={t.id + t.status} tournament={t} />
        </div>
      </div>
    </>
  )
}

const STATUS_HELP: Record<TournamentStatus, string> = {
  DRAFT: 'Solo tú lo ves.',
  REGISTRATION: 'Público. Se inscriben equipos.',
  IN_PROGRESS: 'Rodando. Equipos cerrados.',
  FINISHED: 'Cerrado. Nóminas bloqueadas.',
}

/** The tournament lifecycle as a 4-step strip; the current step carries the accent. */
function StatusStepper({ tournament }: { tournament: Tournament }) {
  const update = useUpdateTournament(tournament.id)
  const current = STATUS_ORDER.indexOf(tournament.status)

  function go(status: TournamentStatus) {
    if (status === tournament.status) return
    const backwards = STATUS_ORDER.indexOf(status) < current
    if (backwards && !confirm(`¿Devolver el torneo a "${STATUS_LABEL[status]}"?`)) return
    update.mutate({ status })
  }

  return (
    <div className="mt-8">
      <ol className="grid grid-cols-2 border-2 border-ink sm:grid-cols-4">
        {STATUS_ORDER.map((s, i) => {
          const active = s === tournament.status
          return (
            <li key={s} className={`${i > 0 ? 'sm:border-l-2' : ''} ${i % 2 === 1 ? 'border-l-2 sm:border-l-2' : ''} ${i >= 2 ? 'border-t-2 sm:border-t-0' : ''} border-ink`}>
              <button
                onClick={() => go(s)}
                disabled={update.isPending}
                aria-current={active ? 'step' : undefined}
                className={`group flex h-full w-full flex-col items-start gap-1 p-4 text-left transition-colors ${
                  active ? 'bg-ink text-paper' : i < current ? 'text-ink/45 hover:bg-ink/5' : 'hover:bg-ink/5'
                }`}
              >
                <span className={`font-mono text-xs ${active ? 'text-accent' : ''}`}>
                  {pad(i + 1)} {i < current && '✓'}
                </span>
                <span className="font-display text-2xl font-black uppercase leading-none">{STATUS_LABEL[s]}</span>
                <span className={`text-xs ${active ? 'text-paper/60' : 'text-ink/50'}`}>{STATUS_HELP[s]}</span>
              </button>
            </li>
          )
        })}
      </ol>
      <div className="mt-3"><ErrorNote error={update.error} /></div>
    </div>
  )
}

function TeamsSection({ tournament }: { tournament: Tournament }) {
  const teams = useTeams(tournament.id)
  const remove = useDeleteTeam(tournament.id)
  const open = tournament.status === 'DRAFT' || tournament.status === 'REGISTRATION'

  return (
    <section>
      <SectionHeading index="01" title="Equipos" aside={<span className="label">{pad(teams.data?.length ?? 0)} inscritos</span>} />
      {teams.isLoading && <PageLoader />}
      <ErrorNote error={teams.error ?? remove.error} />
      {teams.data?.length === 0 && (
        <div className="mt-6"><EmptyState title="Sin equipos">Inscribe el primero con el formulario de abajo.</EmptyState></div>
      )}
      <ul>
        {teams.data?.map((team) => (
          <li key={team.id} className="group flex items-center gap-4 border-b border-ink/15 py-3">
            <TeamBadge shortName={team.shortName} color={team.color} />
            <Link to={`/admin/torneos/${tournament.id}/equipos/${team.id}`} className="min-w-0 flex-1">
              <span className="block font-display text-2xl font-bold uppercase leading-none transition-transform duration-300 group-hover:translate-x-1">
                {team.name}
              </span>
              <span className="font-mono text-xs text-ink/55">
                {pad(team.playerCount)} jugadores{team.delegateName && ` · ${team.delegateName}`}
                {team.delegatePhone && ` · ${team.delegatePhone}`}
              </span>
            </Link>
            <Link
              to={`/admin/torneos/${tournament.id}/equipos/${team.id}`}
              className="hidden font-mono text-xs uppercase tracking-[0.14em] text-ink/60 transition-colors hover:text-ink sm:inline"
            >
              Nómina →
            </Link>
            {open && (
              <button
                onClick={() => confirm(`¿Retirar a ${team.name} del torneo? Se borra su nómina.`) && remove.mutate(team.id)}
                className="font-mono text-xs uppercase tracking-[0.14em] text-ink/40 opacity-100 transition hover:text-accent sm:opacity-0 sm:group-hover:opacity-100 sm:focus:opacity-100"
                aria-label={`Retirar ${team.name}`}
              >
                Retirar
              </button>
            )}
          </li>
        ))}
      </ul>
      {open ? (
        <AddTeamForm tournamentId={tournament.id} />
      ) : (
        <p className="mt-6 font-mono text-xs text-ink/55">
          El torneo ya inició: no se pueden inscribir ni retirar equipos. Las nóminas siguen editables.
        </p>
      )}
    </section>
  )
}

function AddTeamForm({ tournamentId }: { tournamentId: number }) {
  const create = useCreateTeam(tournamentId)
  const empty = { name: '', shortName: '', color: '#121212', delegateName: '', delegatePhone: '' }
  const [form, setForm] = useState(empty)
  const errors = fieldErrors(create.error)
  const set = (k: keyof typeof form) => (e: { target: { value: string } }) => setForm({ ...form, [k]: e.target.value })

  function onSubmit(e: FormEvent) {
    e.preventDefault()
    create.mutate(
      {
        name: form.name,
        shortName: form.shortName || undefined,
        color: form.color,
        delegateName: form.delegateName || undefined,
        delegatePhone: form.delegatePhone || undefined,
      },
      { onSuccess: () => setForm(empty) },
    )
  }

  return (
    <form onSubmit={onSubmit} className="mt-8 border border-dashed border-ink/40 p-5" noValidate>
      <p className="label mb-4">+ Inscribir equipo</p>
      <div className="grid grid-cols-12 gap-x-4 gap-y-5">
        <TextField className="col-span-12 sm:col-span-6" label="Nombre" value={form.name} onChange={set('name')} error={errors.name} placeholder="Rayo del Sur" />
        <TextField className="col-span-6 sm:col-span-3" label="Sigla" value={form.shortName} onChange={set('shortName')} error={errors.shortName} hint="Auto" maxLength={4} placeholder="RDS" />
        <label className="col-span-6 block sm:col-span-3">
          <span className="label">Color</span>
          <input type="color" value={form.color} onChange={set('color')} className="mt-2 h-9 w-full cursor-pointer border border-ink/20 bg-transparent" />
        </label>
        <TextField className="col-span-12 sm:col-span-6" label="Delegado" value={form.delegateName} onChange={set('delegateName')} error={errors.delegateName} hint="Opcional" />
        <TextField className="col-span-12 sm:col-span-6" label="Teléfono" type="tel" value={form.delegatePhone} onChange={set('delegatePhone')} error={errors.delegatePhone} hint="Solo lo ves tú" />
      </div>
      <div className="mt-5 flex flex-wrap items-center gap-4">
        <Button type="submit" busy={create.isPending}>Inscribir</Button>
        <ErrorNote error={Object.keys(errors).length ? null : create.error} />
      </div>
    </form>
  )
}

function DetailsForm({ tournament: t }: { tournament: Tournament }) {
  const navigate = useNavigate()
  const { user } = useAuth()
  const update = useUpdateTournament(t.id)
  const remove = useDeleteTournament()
  const [form, setForm] = useState({
    name: t.name,
    modality: t.modality,
    format: t.format,
    venue: t.venue ?? '',
    startDate: t.startDate ?? '',
  })
  const errors = fieldErrors(update.error)
  const set = (k: keyof typeof form) => (e: { target: { value: string } }) => setForm({ ...form, [k]: e.target.value })
  const canDelete = t.status === 'DRAFT' || user?.role === 'SUPERADMIN'

  function onSubmit(e: FormEvent) {
    e.preventDefault()
    update.mutate({ ...form, startDate: form.startDate || null })
  }

  return (
    <section>
      <SectionHeading index="02" title="Datos" />
      <form onSubmit={onSubmit} className="mt-6 space-y-6" noValidate>
        <TextField label="Nombre" value={form.name} onChange={set('name')} error={errors.name} />
        <div className="grid grid-cols-2 gap-4">
          <SelectField label="Modalidad" value={form.modality} onChange={set('modality')} options={MODALITY_OPTIONS} />
          <SelectField label="Formato" value={form.format} onChange={set('format')} options={FORMAT_OPTIONS} disabled={t.status !== 'DRAFT'} />
        </div>
        <TextField label="Sede" value={form.venue} onChange={set('venue')} error={errors.venue} />
        <TextField label="Fecha de inicio" type="date" value={form.startDate} onChange={set('startDate')} />
        <p className="font-mono text-xs text-ink/50">Organiza: {t.organizerName}</p>
        <div className="flex flex-wrap items-center gap-4">
          <Button type="submit" busy={update.isPending}>Guardar cambios</Button>
          {update.isSuccess && !update.isPending && <span className="font-mono text-xs text-ink/60">✓ Guardado</span>}
        </div>
        <ErrorNote error={Object.keys(errors).length ? null : update.error} />
      </form>

      {canDelete && (
        <div className="mt-12 border-t border-ink/15 pt-6">
          <p className="label">Zona delicada</p>
          <Button
            variant="danger"
            className="mt-3"
            busy={remove.isPending}
            onClick={() =>
              confirm(`¿Eliminar "${t.name}" con todos sus equipos y nóminas? No se puede deshacer.`) &&
              remove.mutate(t.id, { onSuccess: () => navigate('/admin', { replace: true }) })
            }
          >
            Eliminar torneo
          </Button>
          <div className="mt-3"><ErrorNote error={remove.error} /></div>
        </div>
      )}
    </section>
  )
}
