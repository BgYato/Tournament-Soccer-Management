import type { ReactNode } from 'react'

/** Section header with a numbered index, like the boxes of a printed form. */
export function SectionHeading({ index, title, aside }: { index: string; title: string; aside?: ReactNode }) {
  return (
    <div className="flex flex-wrap items-end justify-between gap-4 border-b-2 border-ink pb-2">
      <h2 className="flex items-baseline gap-3">
        <span className="font-mono text-xs text-ink/50">{index}</span>
        <span className="font-display text-headline font-black uppercase">{title}</span>
      </h2>
      {aside}
    </div>
  )
}
