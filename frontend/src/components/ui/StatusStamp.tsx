import { STATUS_LABEL } from '../../lib/labels'
import type { TournamentStatus } from '../../lib/types'

/** Rubber-stamp badge. Only a tournament "en juego" gets the accent: it is the one thing that is live. */
export function StatusStamp({ status, animate = false }: { status: TournamentStatus; animate?: boolean }) {
  const live = status === 'IN_PROGRESS'
  return (
    <span
      className={`inline-block -rotate-3 border-2 px-2 py-0.5 font-mono text-[0.65rem] font-semibold uppercase tracking-[0.18em] ${
        live ? 'border-accent text-accent' : status === 'DRAFT' ? 'border-ink/30 text-ink/50' : 'border-ink text-ink'
      } ${animate ? 'animate-stamp' : ''}`}
    >
      {live && <span className="mr-1.5 inline-block size-1.5 animate-pulse rounded-full bg-accent align-middle" />}
      {STATUS_LABEL[status]}
    </span>
  )
}
