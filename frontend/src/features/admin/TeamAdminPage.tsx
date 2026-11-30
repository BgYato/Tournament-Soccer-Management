import { useState, type FormEvent } from 'react'
import { Link, useParams } from 'react-router'

import { Button } from '../../components/ui/Button'
import { ErrorNote, PageLoader } from '../../components/ui/Feedback'
import { SelectField, TextField } from '../../components/ui/Field'
import { SectionHeading } from '../../components/ui/SectionHeading'
import { TeamBadge } from '../../components/ui/TeamBadge'
import { fieldErrors } from '../../lib/errors'
import { POSITION_LABEL, POSITION_SHORT, pad } from '../../lib/labels'
import { useDeletePlayer, useSavePlayer, useTeam, useTournament, useUpdateTeam } from '../../lib/queries'
import type { Player, PlayerPosition, Team } from '../../lib/types'

const POSITION_OPTIONS = [
  { value: '', label: 'Sin definir' },
  ...Object.entries(POSITION_LABEL).map(([value, label]) => ({ value, label })),
]

export function TeamAdminPage() {
  const params = useParams()
  const tid = Number(params.tournamentId)
  const teamId = Number(params.teamId)
  const tournament = useTournament(tid)
  const team = useTeam(tid, teamId)
  const [editing, setEditing] = useState<Player | null>(null)

  if (team.isLoading) return <PageLoader />
  if (team.error || !team.data) return <ErrorNote error={team.error} />

  const t = team.data
  const locked = tournament.data?.status === 'FINISHED'
  const players = t.players ?? []

  return (
    <>
      <nav className="label">
        <Link to="/admin" className="link-sweep">Torneos</Link> /{' '}
        <Link to={`/admin/torneos/${tid}`} className="link-sweep">{tournament.data?.name ?? '…'}</Link> / {t.name}
      </nav>

      <header className="mt-4 flex flex-wrap items-end gap-6 border-b-2 border-ink pb-6">
        <TeamBadge shortName={t.shortName} color={t.color} size="lg" />
        <div className="flex-1">
          <p className="label">Planilla de jugadores</p>
          <h1 className="mt-2 font-display text-giant font-black uppercase">{t.name}</h1>
        </div>
        <div className="text-right">
          <span className="block font-display text-6xl font-black leading-none">{pad(t.playerCount)}</span>
          <span className="label">activos</span>
        </div>
      </header>

      <div className="mt-10 grid grid-cols-12 gap-x-6 xl:gap-x-10 gap-y-12">
        <section className="col-span-12 xl:col-span-8">
          <SectionHeading index="01" title="Nómina" />
          <RosterTable
            players={players}
            tid={tid}
            teamId={teamId}
            locked={locked}
            editingId={editing?.id}
            onEdit={setEditing}
          />
          {locked ? (
            <p className="mt-6 font-mono text-xs text-ink/55">El torneo terminó: la nómina está cerrada.</p>
          ) : (
            <PlayerForm
              key={editing?.id ?? 'new'}
              tid={tid}
              teamId={teamId}
              player={editing}
              nextNumber={nextFreeNumber(players)}
              onDone={() => setEditing(null)}
            />
          )}
        </section>

        <aside className="col-span-12 xl:col-span-4">
          <TeamForm key={t.id} tid={tid} team={t} />
        </aside>
      </div>
    </>
  )
}

function nextFreeNumber(players: Player[]): number {
  const used = new Set(players.map((p) => p.shirtNumber))
  for (let n = 1; n <= 99; n++) if (!used.has(n)) return n
  return 0
}

interface RosterProps {
  players: Player[]
  tid: number
  teamId: number
  locked: boolean
  editingId?: number
  onEdit: (p: Player) => void
}

function RosterTable({ players, tid, teamId, locked, editingId, onEdit }: RosterProps) {
  const save = useSavePlayer(tid, teamId)
  const remove = useDeletePlayer(tid, teamId)

  if (players.length === 0)
    return <p className="ledger mt-4 py-10 text-center font-mono text-sm text-ink/50">Planilla en blanco. Anota el primer jugador abajo.</p>

  return (
    <>
      <div className="mt-2 overflow-x-auto">
        <table className="w-full min-w-[34rem] border-collapse">
          <thead>
            <tr className="text-left">
              <th className="label w-16 py-2 font-normal">Nº</th>
              <th className="label py-2 font-normal">Jugador</th>
              <th className="label py-2 font-normal">Documento</th>
              <th className="label py-2 font-normal">Pos.</th>
              <th className="py-2" />
            </tr>
          </thead>
          <tbody>
            {players.map((p) => (
              <tr
                key={p.id}
                className={`group border-t border-ink/15 transition-colors ${
                  editingId === p.id ? 'bg-accent/10' : 'hover:bg-ink/[0.03]'
                } ${p.active ? '' : 'text-ink/40'}`}
              >
                <td className="py-2.5 font-display text-3xl font-black leading-none">{p.shirtNumber}</td>
                <td className="py-2.5">
                  <span className={`font-display text-xl font-bold uppercase ${p.active ? '' : 'line-through'}`}>{p.lastName}</span>{' '}
                  <span className="text-sm">{p.firstName}</span>
                  {!p.active && <span className="label ml-2">baja</span>}
                </td>
                <td className="py-2.5 font-mono text-sm">{p.documentNumber}</td>
                <td className="py-2.5 font-mono text-xs">{p.position ? POSITION_SHORT[p.position] : '—'}</td>
                <td className="py-2.5 text-right whitespace-nowrap">
                  {!locked && (
                    <span className="inline-flex gap-3 font-mono text-[0.7rem] uppercase tracking-[0.12em] text-ink/55 transition sm:opacity-0 sm:group-hover:opacity-100 sm:group-focus-within:opacity-100">
                      <button onClick={() => onEdit(p)} className="hover:text-ink">Editar</button>
                      <button onClick={() => save.mutate({ id: p.id, body: { active: !p.active } })} className="hover:text-ink">
                        {p.active ? 'Dar de baja' : 'Reactivar'}
                      </button>
                      <button
                        onClick={() => confirm(`¿Borrar a ${p.firstName} ${p.lastName} de la nómina?`) && remove.mutate(p.id)}
                        className="hover:text-accent"
                      >
                        Borrar
                      </button>
                    </span>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <div className="mt-3"><ErrorNote error={save.error ?? remove.error} /></div>
    </>
  )
}

interface PlayerFormProps {
  tid: number
  teamId: number
  player: Player | null
  nextNumber: number
  onDone: () => void
}

function PlayerForm({ tid, teamId, player, nextNumber, onDone }: PlayerFormProps) {
  const save = useSavePlayer(tid, teamId)
  const empty = {
    firstName: '',
    lastName: '',
    documentNumber: '',
    shirtNumber: String(nextNumber),
    position: '',
    birthDate: '',
  }
  const [form, setForm] = useState(
    player
      ? {
          firstName: player.firstName,
          lastName: player.lastName,
          documentNumber: player.documentNumber ?? '',
          shirtNumber: String(player.shirtNumber),
          position: player.position ?? '',
          birthDate: player.birthDate ?? '',
        }
      : empty,
  )
  const errors = fieldErrors(save.error)
  const set = (k: keyof typeof form) => (e: { target: { value: string } }) => setForm({ ...form, [k]: e.target.value })

  function onSubmit(e: FormEvent) {
    e.preventDefault()
    save.mutate(
      {
        id: player?.id,
        body: {
          firstName: form.firstName,
          lastName: form.lastName,
          documentNumber: form.documentNumber,
          shirtNumber: form.shirtNumber === '' ? undefined : Number(form.shirtNumber),
          position: (form.position || null) as PlayerPosition | null,
          birthDate: form.birthDate || null,
        },
      },
      {
        onSuccess: () => {
          if (player) onDone()
          else setForm({ ...empty, shirtNumber: '' })
        },
      },
    )
  }

  return (
    <form onSubmit={onSubmit} className={`mt-8 border p-5 ${player ? 'border-accent' : 'border-dashed border-ink/40'}`} noValidate>
      <p className="label mb-4">{player ? `Editando a ${player.firstName} ${player.lastName}` : '+ Anotar jugador'}</p>
      <div className="grid grid-cols-12 gap-x-4 gap-y-5">
        <TextField className="col-span-3 sm:col-span-2" label="Nº" type="number" min={0} max={99} value={form.shirtNumber} onChange={set('shirtNumber')} error={errors.shirtNumber} />
        <TextField className="col-span-9 sm:col-span-5" label="Nombres" value={form.firstName} onChange={set('firstName')} error={errors.firstName} />
        <TextField className="col-span-12 sm:col-span-5" label="Apellidos" value={form.lastName} onChange={set('lastName')} error={errors.lastName} />
        <TextField className="col-span-12 sm:col-span-5" label="Documento" value={form.documentNumber} onChange={set('documentNumber')} error={errors.documentNumber} hint="Privado" />
        <SelectField className="col-span-6 sm:col-span-3" label="Posición" value={form.position} onChange={set('position')} options={POSITION_OPTIONS} />
        <TextField className="col-span-6 sm:col-span-4" label="Nacimiento" type="date" value={form.birthDate} onChange={set('birthDate')} error={errors.birthDate} hint="Opcional" />
      </div>
      <div className="mt-5 flex flex-wrap items-center gap-4">
        <Button type="submit" busy={save.isPending}>{player ? 'Guardar' : 'Anotar en planilla'}</Button>
        {player && <Button type="button" variant="ghost" onClick={onDone}>Cancelar</Button>}
        <ErrorNote error={Object.keys(errors).length ? null : save.error} />
      </div>
    </form>
  )
}

function TeamForm({ tid, team }: { tid: number; team: Team }) {
  const update = useUpdateTeam(tid, team.id)
  const [form, setForm] = useState({
    name: team.name,
    shortName: team.shortName,
    color: team.color ?? '#121212',
    delegateName: team.delegateName ?? '',
    delegatePhone: team.delegatePhone ?? '',
  })
  const errors = fieldErrors(update.error)
  const set = (k: keyof typeof form) => (e: { target: { value: string } }) => setForm({ ...form, [k]: e.target.value })

  return (
    <section className="xl:sticky xl:top-12">
      <SectionHeading index="02" title="Equipo" />
      <form
        onSubmit={(e) => {
          e.preventDefault()
          update.mutate(form)
        }}
        className="mt-6 space-y-6"
        noValidate
      >
        <TextField label="Nombre" value={form.name} onChange={set('name')} error={errors.name} />
        <div className="grid grid-cols-2 gap-4">
          <TextField label="Sigla" value={form.shortName} maxLength={4} onChange={set('shortName')} error={errors.shortName} />
          <label className="block">
            <span className="label">Color</span>
            <input type="color" value={form.color} onChange={set('color')} className="mt-2 h-9 w-full cursor-pointer border border-ink/20 bg-transparent" />
          </label>
        </div>
        <TextField label="Delegado" value={form.delegateName} onChange={set('delegateName')} error={errors.delegateName} />
        <TextField label="Teléfono del delegado" type="tel" value={form.delegatePhone} onChange={set('delegatePhone')} error={errors.delegatePhone} />
        <div className="flex items-center gap-4">
          <Button type="submit" busy={update.isPending}>Guardar equipo</Button>
          {update.isSuccess && !update.isPending && <span className="font-mono text-xs text-ink/60">✓ Guardado</span>}
        </div>
        <ErrorNote error={Object.keys(errors).length ? null : update.error} />
      </form>
    </section>
  )
}
