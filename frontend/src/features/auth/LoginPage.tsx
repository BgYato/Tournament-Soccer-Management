import { useState, type FormEvent } from 'react'
import { Navigate, useLocation, useNavigate } from 'react-router'

import { useAuth } from '../../auth/useAuth'
import { Wordmark } from '../../components/layout/PublicLayout'
import { Button } from '../../components/ui/Button'
import { ErrorNote } from '../../components/ui/Feedback'
import { TextField } from '../../components/ui/Field'

export function LoginPage() {
  const { login, status } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const from = (location.state as { from?: string } | null)?.from ?? '/admin'
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState<unknown>(null)
  const [busy, setBusy] = useState(false)

  if (status === 'authenticated') return <Navigate to={from} replace />

  async function onSubmit(e: FormEvent) {
    e.preventDefault()
    setBusy(true)
    setError(null)
    try {
      await login(email, password)
      navigate(from, { replace: true })
    } catch (err) {
      setError(err)
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="grid min-h-dvh grid-cols-12">
      {/* Left: oversized editorial block. Hidden on mobile to keep the form first. */}
      <aside className="relative col-span-12 hidden overflow-hidden bg-ink p-10 text-paper lg:col-span-7 lg:flex lg:flex-col lg:justify-between">
        <span className="label text-paper/50">Acceso de organizadores</span>
        <p className="font-display text-mega font-black uppercase">
          Pita
          <br />
          el inicio<span className="text-accent">.</span>
        </p>
        <p className="max-w-sm text-sm text-paper/60">
          Las cuentas de organizador las crea el administrador de la plataforma. Si necesitas una, pídesela.
        </p>
        <span
          className="pointer-events-none absolute -right-24 -bottom-24 size-96 rounded-full border-[3px] border-paper/10"
          aria-hidden
        />
      </aside>

      <main className="col-span-12 flex flex-col justify-center px-6 py-12 sm:px-12 lg:col-span-5">
        <div className="mb-14"><Wordmark /></div>
        <p className="label">Ingreso</p>
        <h1 className="mt-1 font-display text-headline font-black uppercase">Tu planilla te espera</h1>

        <form onSubmit={onSubmit} className="mt-10 max-w-md space-y-7" noValidate>
          <TextField label="Correo" type="email" autoComplete="email" required value={email} onChange={(e) => setEmail(e.target.value)} />
          <TextField label="Contraseña" type="password" autoComplete="current-password" required value={password} onChange={(e) => setPassword(e.target.value)} />
          <ErrorNote error={error} />
          <Button type="submit" variant="primary" busy={busy} className="w-full sm:w-auto">
            Entrar al panel →
          </Button>
        </form>
      </main>
    </div>
  )
}
