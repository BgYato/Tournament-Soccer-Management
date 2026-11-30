import { useState, type FormEvent } from 'react'

import { useAuth } from '../../auth/useAuth'
import { Button } from '../../components/ui/Button'
import { ErrorNote, PageLoader } from '../../components/ui/Feedback'
import { TextField } from '../../components/ui/Field'
import { SectionHeading } from '../../components/ui/SectionHeading'
import { fieldErrors } from '../../lib/errors'
import { ROLE_LABEL, formatDate, pad } from '../../lib/labels'
import { useCreateOrganizer, useUpdateUser, useUsers } from '../../lib/queries'

export function UsersPage() {
  const { user: me } = useAuth()
  const users = useUsers()
  const update = useUpdateUser()

  return (
    <>
      <p className="label">Solo superadmin</p>
      <h1 className="mt-2 font-display text-giant font-black uppercase">Usuarios</h1>

      <div className="mt-10 grid grid-cols-12 gap-x-6 xl:gap-x-10 gap-y-12">
        <section className="col-span-12 xl:col-span-8">
          <SectionHeading index="01" title="Cuentas" aside={<span className="label">{pad(users.data?.length ?? 0)} en total</span>} />
          {users.isLoading && <PageLoader />}
          <ErrorNote error={users.error ?? update.error} />
          <ul>
            {users.data?.map((u) => (
              <li key={u.id} className={`flex flex-wrap items-center gap-x-6 gap-y-1 border-b border-ink/15 py-4 ${u.active ? '' : 'text-ink/40'}`}>
                <span className="min-w-0 flex-1">
                  <span className="block font-display text-2xl font-bold uppercase leading-none">{u.name}</span>
                  <span className="font-mono text-xs">{u.email}</span>
                </span>
                <span className="label">{ROLE_LABEL[u.role]}</span>
                <span className="font-mono text-xs text-ink/50">Desde {formatDate(u.createdAt)}</span>
                {u.id !== me?.id ? (
                  <button
                    onClick={() => update.mutate({ id: u.id, body: { active: !u.active } })}
                    className={`min-w-28 border px-3 py-1 font-mono text-[0.7rem] uppercase tracking-[0.12em] transition-colors ${
                      u.active ? 'border-ink/30 text-ink hover:border-accent hover:text-accent' : 'border-ink bg-ink text-paper'
                    }`}
                  >
                    {u.active ? 'Desactivar' : 'Reactivar'}
                  </button>
                ) : (
                  <span className="min-w-28 text-center font-mono text-[0.7rem] uppercase tracking-[0.12em] text-ink/40">Tú</span>
                )}
              </li>
            ))}
          </ul>
        </section>
        <aside className="col-span-12 xl:col-span-4">
          <CreateOrganizerForm />
        </aside>
      </div>
    </>
  )
}

function CreateOrganizerForm() {
  const create = useCreateOrganizer()
  const empty = { name: '', email: '', password: '' }
  const [form, setForm] = useState(empty)
  const errors = fieldErrors(create.error)
  const set = (k: keyof typeof form) => (e: { target: { value: string } }) => setForm({ ...form, [k]: e.target.value })

  function onSubmit(e: FormEvent) {
    e.preventDefault()
    create.mutate(form, { onSuccess: () => setForm(empty) })
  }

  return (
    <form onSubmit={onSubmit} className="border-2 border-ink p-6 xl:sticky xl:top-12" noValidate>
      <p className="label">Nueva cuenta</p>
      <h2 className="mt-1 font-display text-4xl font-black uppercase">Organizador</h2>
      <div className="mt-6 space-y-6">
        <TextField label="Nombre" value={form.name} onChange={set('name')} error={errors.name} />
        <TextField label="Correo" type="email" value={form.email} onChange={set('email')} error={errors.email} />
        <TextField label="Contraseña inicial" type="password" autoComplete="new-password" value={form.password} onChange={set('password')} error={errors.password} hint="Mín. 8" />
        <ErrorNote error={Object.keys(errors).length ? null : create.error} />
        {create.isSuccess && <p className="font-mono text-xs">✓ Cuenta creada. Comparte el correo y la contraseña con el organizador.</p>}
        <Button type="submit" variant="primary" busy={create.isPending} className="w-full">Crear organizador →</Button>
      </div>
    </form>
  )
}
