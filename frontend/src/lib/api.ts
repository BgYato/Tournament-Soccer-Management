/**
 * Fetch wrapper for the backend.
 * - The access token lives only in memory.
 * - The refresh token is an httpOnly cookie the browser sends to /api/auth/* by itself.
 * - On a 401, one silent refresh is attempted (shared between concurrent requests) and the call retried.
 */
import type { AuthResponse } from './types'

export class ApiError extends Error {
  readonly status: number
  readonly code?: string
  readonly fields?: Record<string, string>

  constructor(status: number, message: string, code?: string, fields?: Record<string, string>) {
    super(message)
    this.status = status
    this.code = code
    this.fields = fields
  }
}

type SessionListener = (auth: AuthResponse | null) => void

let accessToken: string | null = null
let refreshing: Promise<AuthResponse | null> | null = null
const listeners = new Set<SessionListener>()

export function onSessionChange(listener: SessionListener): () => void {
  listeners.add(listener)
  return () => listeners.delete(listener)
}

export function setSession(auth: AuthResponse | null): void {
  accessToken = auth?.accessToken ?? null
  listeners.forEach((l) => l(auth))
}

/** Asks for a new access token using the refresh cookie. Resolves null when there is no valid session. */
export function refreshSession(): Promise<AuthResponse | null> {
  refreshing ??= fetch('/api/auth/refresh', { method: 'POST', credentials: 'same-origin' })
    .then(async (res) => (res.ok ? ((await res.json()) as AuthResponse) : null))
    .catch(() => null)
    .then((auth) => {
      setSession(auth)
      return auth
    })
    .finally(() => {
      refreshing = null
    })
  return refreshing
}

interface RequestOptions {
  method?: 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE'
  body?: unknown
}

export async function api<T>(path: string, options: RequestOptions = {}, retried = false): Promise<T> {
  const headers: Record<string, string> = {}
  if (options.body !== undefined) headers['Content-Type'] = 'application/json'
  if (accessToken) headers.Authorization = `Bearer ${accessToken}`

  let res: Response
  try {
    res = await fetch(path, {
      method: options.method ?? 'GET',
      headers,
      body: options.body !== undefined ? JSON.stringify(options.body) : undefined,
      credentials: 'same-origin',
    })
  } catch {
    throw new ApiError(0, 'No hay conexión con el servidor.')
  }

  if (res.status === 401 && !retried && !path.startsWith('/api/auth/')) {
    const auth = await refreshSession()
    if (auth) return api<T>(path, options, true)
  }

  if (!res.ok) {
    const data = await res.json().catch(() => null)
    throw new ApiError(
      res.status,
      data?.description ?? 'Algo salió mal. Intenta de nuevo.',
      data?.code,
      data?.fields,
    )
  }
  if (res.status === 204) return undefined as T
  return (await res.json()) as T
}
