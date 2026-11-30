import { useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router'

import { useAuth } from '../../auth/useAuth'
import { Button } from '../../components/ui/Button'
import { EmptyState, ErrorNote, PageLoader } from '../../components/ui/Feedback'
import { SelectField, TextField } from '../../components/ui/Field'
import { StatusStamp } from '../../components/ui/StatusStamp'
import { fieldErrors } from '../../lib/errors'
import { FORMAT_LABEL, MODALITY_LABEL, formatDate, pad } from '../../lib/labels'
import { useCreateTournament, useTournaments, useUsers } from '../../lib/queries'
import type { TournamentFormat, TournamentModality } from '../../lib/types'

const MODALITY_OPTIONS = Object.entries(MODALITY_LABEL).map(([value, label]) => ({ value, label }))
const FORMAT_OPTIONS = Object.entries(FORMAT_LABEL).map(([value, label]) => ({ value, label }))

export function DashboardPage() {
  const { user } = useAuth()
  const isSuper = user?.role === 'SUPERADMIN'
  const { data, isLoading, error } = useTournaments()

  return (
    <div className="grid grid-cols-12 gap-x-6 xl:gap-x-10 gap-y-12">
      <section className="col-span-12 xl:col-span-8">
        <p className="label">{isSuper ? 'Vista global' : `Hola, ${user?.name.split(' ')[0]}`}</p>
        <h1 className="mt-2 font-display text-giant font-black uppercase">
          {isSuper ? 'Todos los torneos' : 'Mis torneos'}
        </h1>

        <div className="mt-8">
          {isLoading && <PageLoader />}
          <ErrorNote error={error} />
          {data?.length === 0 && (
            <EmptyState title="Sin torneos aún">Crea el primero con el formulario de la derecha.</EmptyState>
          )}
          <ol className="border-t-2 border-ink">
            {data?.map((t, i) => (
              <li key={t.id}>
                <Link
                  to={`/admin/torneos/${t.id}`}
                  className="group grid grid-cols-[2.5rem_1fr_auto] items-center gap-4 border-b border-ink/15 py-4 transition-colors hover:bg-ink/[0.03]"
                >
                  <span className="font-mono text-xs text-ink/45">{pad(i + 1)}</span>
                  <span>
                    <span className="block font-display text-2xl font-bold uppercase leading-none transition-transform duration-300 group-hover:translate-x-1">
                      {t.name}
                    </span>
                    <span className="font-mono text-xs text-ink/55">
                      {MODALITY_LABEL[t.modality]} · {FORMAT_LABEL[t.format]} · {formatDate(t.startDate)}
                      {isSuper && ` · ${t.organizerName}`}
                    </span>
                  </span>
                  <StatusStamp status={t.status} />
                </Link>
              </li>
            ))}
          </ol>
        </div>
      </section>

      <aside className="col-span-12 xl:col-span-4">
        <div className="xl:sticky xl:top-12">
          <CreateTournamentForm isSuper={isSuper} />
        </div>
      </aside>
    </div>
  )
}

function CreateTournamentForm({ isSuper }: { isSuper: boolean }) {
  const navigate = useNavigate()
  const create = useCreateTournament()
  const organizers = useUsers(isSuper)
  const [form, setForm] = useState({
    name: '',
    modality: 'BANQUITAS' as TournamentModality,
    format: 'LEAGUE' as TournamentFormat,
    venue: '',
    startDate: '',
    organizerId: '',
  })
  const errors = fieldErrors(create.error)
  const set = (k: keyof typeof form) => (e: { target: { value: string } }) => setForm({ ...form, [k]: e.target.value })

  function onSubmit(e: FormEvent) {
    e.preventDefault()
    create.mutate(
      {
        name: form.name,
        modality: form.modality,
        format: form.format,
        venue: form.venue || undefined,
        startDate: form.startDate || null,
        organizerId: form.organizerId ? Number(form.organizerId) : undefined,
      },
      { onSuccess: (t) => navigate(`/admin/torneos/${t.id}`) },
    )
  }

  const organizerOptions = [
    { value: '', label: 'Yo mismo' },
    ...(organizers.data ?? [])
      .filter((u) => u.role === 'ORGANIZER' && u.active)
      .map((u) => ({ value: String(u.id), label: u.name })),
  ]

  return (
    <form onSubmit={onSubmit} className="border-2 border-ink bg-paper p-6" noValidate>
      <p className="label">Nueva planilla</p>
      <h2 className="mt-1 font-display text-4xl font-black uppercase">Crear torneo</h2>
      <div className="mt-6 space-y-6">
        <TextField label="Nombre" required value={form.name} onChange={set('name')} error={errors.name} placeholder="Copa Banquitas del Parque" />
        <div className="grid grid-cols-2 gap-4">
          <SelectField label="Modalidad" value={form.modality} onChange={set('modality')} options={MODALITY_OPTIONS} />
          <SelectField label="Formato" value={form.format} onChange={set('format')} options={FORMAT_OPTIONS} />
        </div>
        <TextField label="Sede" value={form.venue} onChange={set('venue')} error={errors.venue} hint="Opcional" placeholder="Cancha sintética La 40" />
        <TextField label="Fecha de inicio" type="date" value={form.startDate} onChange={set('startDate')} hint="Opcional" />
        {isSuper && (
          <SelectField label="Organizador" value={form.organizerId} onChange={set('organizerId')} options={organizerOptions} />
        )}
        <ErrorNote error={Object.keys(errors).length ? null : create.error} />
        <Button type="submit" variant="primary" busy={create.isPending} className="w-full">
          Crear torneo →
        </Button>
        <p className="font-mono text-xs text-ink/50">Se crea como borrador: el público no lo ve hasta que abras inscripciones.</p>
      </div>
    </form>
  )
}
