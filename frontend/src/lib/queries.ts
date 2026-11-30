import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'

import { api } from './api'
import type { Player, Team, Tournament, TournamentStatus, User } from './types'

export const keys = {
  publicTournaments: ['public', 'tournaments'] as const,
  publicTournament: (slug: string) => ['public', 'tournament', slug] as const,
  publicTeams: (slug: string) => ['public', 'teams', slug] as const,
  publicTeam: (slug: string, id: number) => ['public', 'team', slug, id] as const,
  tournaments: ['tournaments'] as const,
  tournament: (id: number) => ['tournament', id] as const,
  teams: (tid: number) => ['teams', tid] as const,
  team: (tid: number, id: number) => ['team', tid, id] as const,
  users: ['users'] as const,
}

// ---- public -------------------------------------------------------------

export const usePublicTournaments = () =>
  useQuery({ queryKey: keys.publicTournaments, queryFn: () => api<Tournament[]>('/api/public/tournaments') })

export const usePublicTournament = (slug: string) =>
  useQuery({ queryKey: keys.publicTournament(slug), queryFn: () => api<Tournament>(`/api/public/tournaments/${slug}`) })

export const usePublicTeams = (slug: string) =>
  useQuery({ queryKey: keys.publicTeams(slug), queryFn: () => api<Team[]>(`/api/public/tournaments/${slug}/teams`) })

export const usePublicTeam = (slug: string, id: number) =>
  useQuery({
    queryKey: keys.publicTeam(slug, id),
    queryFn: () => api<Team>(`/api/public/tournaments/${slug}/teams/${id}`),
  })

// ---- tournaments (managed) ---------------------------------------------

export interface TournamentInput {
  name?: string
  modality?: Tournament['modality']
  format?: Tournament['format']
  status?: TournamentStatus
  venue?: string
  startDate?: string | null
  organizerId?: number
}

export const useTournaments = () =>
  useQuery({ queryKey: keys.tournaments, queryFn: () => api<Tournament[]>('/api/tournaments') })

export const useTournament = (id: number) =>
  useQuery({ queryKey: keys.tournament(id), queryFn: () => api<Tournament>(`/api/tournaments/${id}`) })

export function useCreateTournament() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (body: TournamentInput) => api<Tournament>('/api/tournaments', { method: 'POST', body }),
    onSuccess: () => qc.invalidateQueries({ queryKey: keys.tournaments }),
  })
}

export function useUpdateTournament(id: number) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (body: TournamentInput) => api<Tournament>(`/api/tournaments/${id}`, { method: 'PATCH', body }),
    onSuccess: (t) => {
      qc.setQueryData(keys.tournament(id), t)
      void qc.invalidateQueries({ queryKey: keys.tournaments })
      void qc.invalidateQueries({ queryKey: ['public'] })
    },
  })
}

export function useDeleteTournament() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (id: number) => api<void>(`/api/tournaments/${id}`, { method: 'DELETE' }),
    onSuccess: () => qc.invalidateQueries({ queryKey: keys.tournaments }),
  })
}

// ---- teams ---------------------------------------------------------------

export interface TeamInput {
  name?: string
  shortName?: string
  color?: string
  delegateName?: string
  delegatePhone?: string
}

export const useTeams = (tid: number) =>
  useQuery({ queryKey: keys.teams(tid), queryFn: () => api<Team[]>(`/api/tournaments/${tid}/teams`) })

export const useTeam = (tid: number, id: number) =>
  useQuery({ queryKey: keys.team(tid, id), queryFn: () => api<Team>(`/api/tournaments/${tid}/teams/${id}`) })

function useTeamInvalidation(tid: number) {
  const qc = useQueryClient()
  return () => {
    void qc.invalidateQueries({ queryKey: keys.teams(tid) })
    void qc.invalidateQueries({ queryKey: ['team', tid] })
    void qc.invalidateQueries({ queryKey: ['public'] })
  }
}

export function useCreateTeam(tid: number) {
  const invalidate = useTeamInvalidation(tid)
  return useMutation({
    mutationFn: (body: TeamInput) => api<Team>(`/api/tournaments/${tid}/teams`, { method: 'POST', body }),
    onSuccess: invalidate,
  })
}

export function useUpdateTeam(tid: number, id: number) {
  const invalidate = useTeamInvalidation(tid)
  return useMutation({
    mutationFn: (body: TeamInput) => api<Team>(`/api/tournaments/${tid}/teams/${id}`, { method: 'PATCH', body }),
    onSuccess: invalidate,
  })
}

export function useDeleteTeam(tid: number) {
  const invalidate = useTeamInvalidation(tid)
  return useMutation({
    mutationFn: (id: number) => api<void>(`/api/tournaments/${tid}/teams/${id}`, { method: 'DELETE' }),
    onSuccess: invalidate,
  })
}

// ---- players -------------------------------------------------------------

export interface PlayerInput {
  firstName?: string
  lastName?: string
  documentNumber?: string
  shirtNumber?: number
  position?: Player['position']
  birthDate?: string | null
  active?: boolean
}

export function useSavePlayer(tid: number, teamId: number) {
  const invalidate = useTeamInvalidation(tid)
  return useMutation({
    mutationFn: ({ id, body }: { id?: number; body: PlayerInput }) =>
      id
        ? api<Player>(`/api/tournaments/${tid}/teams/${teamId}/players/${id}`, { method: 'PATCH', body })
        : api<Player>(`/api/tournaments/${tid}/teams/${teamId}/players`, { method: 'POST', body }),
    onSuccess: invalidate,
  })
}

export function useDeletePlayer(tid: number, teamId: number) {
  const invalidate = useTeamInvalidation(tid)
  return useMutation({
    mutationFn: (id: number) =>
      api<void>(`/api/tournaments/${tid}/teams/${teamId}/players/${id}`, { method: 'DELETE' }),
    onSuccess: invalidate,
  })
}

// ---- users (superadmin) ----------------------------------------------------

export const useUsers = (enabled = true) =>
  useQuery({ queryKey: keys.users, queryFn: () => api<User[]>('/api/admin/users'), enabled })

export function useCreateOrganizer() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (body: { name: string; email: string; password: string }) =>
      api<User>('/api/admin/users/organizers', { method: 'POST', body }),
    onSuccess: () => qc.invalidateQueries({ queryKey: keys.users }),
  })
}

export function useUpdateUser() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: ({ id, body }: { id: number; body: { name?: string; active?: boolean } }) =>
      api<User>(`/api/admin/users/${id}`, { method: 'PATCH', body }),
    onSuccess: () => qc.invalidateQueries({ queryKey: keys.users }),
  })
}
