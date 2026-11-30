/** Scoreboard-style abbreviation with the team's jersey color as a side stripe. */
export function TeamBadge({ shortName, color, size = 'md' }: { shortName: string; color?: string | null; size?: 'md' | 'lg' }) {
  const box = size === 'lg' ? 'h-16 min-w-24 text-3xl' : 'h-9 min-w-14 text-base'
  return (
    <span className={`inline-flex items-stretch border border-ink bg-paper ${box}`}>
      <span className="w-1.5 shrink-0" style={{ background: color ?? 'var(--color-ink)' }} aria-hidden />
      <span className="flex flex-1 items-center justify-center px-2 font-display font-black tracking-wide">
        {shortName}
      </span>
    </span>
  )
}
