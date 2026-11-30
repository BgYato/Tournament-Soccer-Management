import type { ReactNode } from 'react'

import { ApiError } from '../../lib/api'

export function PageLoader() {
  return (
    <div className="flex min-h-[40vh] items-center justify-center" role="status" aria-label="Cargando">
      <div className="flex gap-1.5">
        {[0, 1, 2].map((i) => (
          <span
            key={i}
            className="size-2.5 animate-pulse bg-ink"
            style={{ animationDelay: `${i * 150}ms` }}
          />
        ))}
      </div>
    </div>
  )
}

export function ErrorNote({ error }: { error: unknown }) {
  if (!error) return null
  const message = error instanceof ApiError ? error.message : 'Algo salió mal. Intenta de nuevo.'
  return (
    <p role="alert" className="border-l-4 border-accent bg-accent/10 px-4 py-3 font-mono text-sm">
      {message}
    </p>
  )
}

export function EmptyState({ title, children }: { title: string; children?: ReactNode }) {
  return (
    <div className="border border-dashed border-ink/30 px-6 py-12 text-center">
      <p className="font-display text-3xl font-bold uppercase">{title}</p>
      {children && <div className="mx-auto mt-2 max-w-sm text-ink/60">{children}</div>}
    </div>
  )
}
