export type Role = 'SUPERADMIN' | 'ORGANIZER'
export type TournamentModality = 'BANQUITAS' | 'MICROFUTBOL' | 'FOOTBALL_5' | 'FOOTBALL_7' | 'FOOTBALL_11'
export type TournamentFormat = 'LEAGUE' | 'GROUPS_AND_KNOCKOUT'
export type TournamentStatus = 'DRAFT' | 'REGISTRATION' | 'IN_PROGRESS' | 'FINISHED'
export type PlayerPosition = 'GOALKEEPER' | 'DEFENDER' | 'MIDFIELDER' | 'FORWARD'

export interface User {
  id: number
  name: string
  email: string
  role: Role
  active: boolean
  createdAt: string
}

export interface AuthResponse {
  accessToken: string
  tokenType: string
  expiresIn: number
  user: User
}

export interface Tournament {
  id: number
  name: string
  slug: string
  modality: TournamentModality
  format: TournamentFormat
  status: TournamentStatus
  venue?: string | null
  startDate?: string | null
  organizerId: number
  organizerName: string
  createdAt: string
}

export interface Player {
  id: number
  teamId: number
  firstName: string
  lastName: string
  documentNumber?: string
  shirtNumber: number
  position?: PlayerPosition | null
  birthDate?: string | null
  active: boolean
}

export interface Team {
  id: number
  tournamentId: number
  name: string
  shortName: string
  color?: string | null
  delegateName?: string | null
  delegatePhone?: string | null
  playerCount: number
  players?: Player[]
}
