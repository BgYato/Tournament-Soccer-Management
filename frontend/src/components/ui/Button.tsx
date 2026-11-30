import type { ButtonHTMLAttributes } from 'react'

type Variant = 'primary' | 'ink' | 'ghost' | 'danger'

const VARIANTS: Record<Variant, string> = {
  // Accent is reserved for the single main action of a view.
  primary: 'bg-accent text-ink border-ink shadow-[3px_3px_0_0_var(--color-ink)] hover:shadow-[5px_5px_0_0_var(--color-ink)] hover:-translate-x-0.5 hover:-translate-y-0.5 active:translate-x-0.5 active:translate-y-0.5 active:shadow-none',
  ink: 'bg-ink text-paper border-ink hover:bg-ink/85',
  ghost: 'bg-transparent text-ink border-ink/25 hover:border-ink',
  danger: 'bg-transparent text-ink border-ink/25 hover:border-accent hover:text-accent',
}

interface Props extends ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: Variant
  busy?: boolean
}

export function Button({ variant = 'ink', busy, className = '', children, disabled, ...rest }: Props) {
  return (
    <button
      {...rest}
      disabled={disabled || busy}
      className={`inline-flex items-center justify-center gap-2 border px-5 py-2.5 font-mono text-xs font-medium uppercase tracking-[0.14em] transition-all duration-200 ease-[var(--ease-snap)] disabled:pointer-events-none disabled:opacity-40 ${VARIANTS[variant]} ${className}`}
    >
      {busy && <span className="size-2 animate-pulse bg-current" aria-hidden />}
      {children}
    </button>
  )
}
