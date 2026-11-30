import type { PlayerPosition, Role, TournamentFormat, TournamentModality, TournamentStatus } from './types'

export const MODALITY_LABEL: Record<TournamentModality, string> = {
  BANQUITAS: 'Banquitas',
  MICROFUTBOL: 'Microfútbol',
  FOOTBALL_5: 'Fútbol 5',
  FOOTBALL_7: 'Fútbol 7',
  FOOTBALL_11: 'Fútbol 11',
}

export const FORMAT_LABEL: Record<TournamentFormat, string> = {
  LEAGUE: 'Liga · todos contra todos',
  GROUPS_AND_KNOCKOUT: 'Grupos + eliminatoria',
}

export const STATUS_LABEL: Record<TournamentStatus, string> = {
  DRAFT: 'Borrador',
  REGISTRATION: 'Inscripciones',
  IN_PROGRESS: 'En juego',
  FINISHED: 'Finalizado',
}

export const STATUS_ORDER: TournamentStatus[] = ['DRAFT', 'REGISTRATION', 'IN_PROGRESS', 'FINISHED']

export const POSITION_LABEL: Record<PlayerPosition, string> = {
  GOALKEEPER: 'Arquero',
  DEFENDER: 'Defensa',
  MIDFIELDER: 'Volante',
  FORWARD: 'Delantero',
}

export const POSITION_SHORT: Record<PlayerPosition, string> = {
  GOALKEEPER: 'ARQ',
  DEFENDER: 'DEF',
  MIDFIELDER: 'VOL',
  FORWARD: 'DEL',
}

export const ROLE_LABEL: Record<Role, string> = {
  SUPERADMIN: 'Superadmin',
  ORGANIZER: 'Organizador',
}

export function formatDate(iso?: string | null): string {
  if (!iso) return '—'
  const [y, m, d] = iso.slice(0, 10).split('-').map(Number)
  return new Date(y, m - 1, d).toLocaleDateString('es-CO', { day: '2-digit', month: 'short', year: 'numeric' })
}

export function pad(n: number, width = 2): string {
  return String(n).padStart(width, '0')
}
