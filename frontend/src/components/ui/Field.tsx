import type { InputHTMLAttributes, ReactNode, SelectHTMLAttributes } from 'react'

interface WrapperProps {
  label: string
  error?: string
  hint?: string
  children: ReactNode
  className?: string
}

function FieldWrapper({ label, error, hint, children, className = '' }: WrapperProps) {
  return (
    <label className={`group block ${className}`}>
      <span className="label flex justify-between gap-2 group-focus-within:text-ink">
        {label}
        {hint && !error && <span className="normal-case tracking-normal text-ink/40">{hint}</span>}
      </span>
      {children}
      {error && (
        <span role="alert" className="mt-1 block font-mono text-xs text-accent">
          ↳ {error}
        </span>
      )}
    </label>
  )
}

const INPUT =
  'mt-1 block w-full border-0 border-b-2 border-ink/20 bg-transparent px-0 py-2 text-base outline-none transition-colors placeholder:text-ink/30 focus:border-accent aria-[invalid=true]:border-accent'

interface InputProps extends InputHTMLAttributes<HTMLInputElement> {
  label: string
  error?: string
  hint?: string
}

export function TextField({ label, error, hint, className, ...rest }: InputProps) {
  return (
    <FieldWrapper label={label} error={error} hint={hint} className={className}>
      <input {...rest} aria-invalid={!!error} className={INPUT} />
    </FieldWrapper>
  )
}

interface SelectProps extends SelectHTMLAttributes<HTMLSelectElement> {
  label: string
  error?: string
  options: { value: string; label: string }[]
}

export function SelectField({ label, error, options, className, ...rest }: SelectProps) {
  return (
    <FieldWrapper label={label} error={error} className={className}>
      <select {...rest} aria-invalid={!!error} className={`${INPUT} cursor-pointer appearance-none`}>
        {options.map((o) => (
          <option key={o.value} value={o.value}>
            {o.label}
          </option>
        ))}
      </select>
    </FieldWrapper>
  )
}
