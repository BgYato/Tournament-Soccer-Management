import { Link } from 'react-router'

import { EmptyState, ErrorNote, PageLoader } from '../../components/ui/Feedback'
import { StatusStamp } from '../../components/ui/StatusStamp'
import { FORMAT_LABEL, MODALITY_LABEL, formatDate, pad } from '../../lib/labels'
import { usePublicTournaments } from '../../lib/queries'

const SEASON = new Date().getFullYear()

export function HomePage() {
  const { data, isLoading, error } = usePublicTournaments()
  const live = data?.filter((t) => t.status === 'IN_PROGRESS').length ?? 0

  return (
    <>
      {/* Masthead: asymmetric, the title bleeds over 9 columns, the side note sits low on the right. */}
      <section className="grid grid-cols-12 gap-x-6 border-b-2 border-ink pt-10 pb-8 sm:pt-16">
        <p className="label col-span-12 mb-6">Hoja oficial · Temporada {SEASON}</p>
        <h1 className="col-span-12 font-display text-mega font-black uppercase lg:col-span-9">
          Torneos
          <br />
          <span className="ml-[8%] inline-block">de barrio</span>
          <span className="text-accent">.</span>
        </h1>
        <div className="col-span-12 mt-8 flex flex-col justify-end gap-5 lg:col-span-3 lg:mt-0">
          <p className="max-w-xs text-ink/75">
            Tabla, nóminas y resultados de las banquitas y el micro de tu cuadra. Sin grupos de WhatsApp perdidos ni
            planillas mojadas.
          </p>
          <dl className="grid grid-cols-2 border-t border-ink/20 pt-3">
            <div>
              <dt className="label">Torneos</dt>
              <dd className="font-display text-5xl font-black">{pad(data?.length ?? 0)}</dd>
            </div>
            <div>
              <dt className="label">En juego</dt>
              <dd className={`font-display text-5xl font-black ${live ? 'text-accent' : ''}`}>{pad(live)}</dd>
            </div>
          </dl>
        </div>
      </section>

      <section className="mt-14 grid grid-cols-12 gap-x-6">
        <div className="col-span-12 mb-6 lg:col-span-3 lg:mb-0">
          <div className="lg:sticky lg:top-8">
            <p className="label">01 — Índice</p>
            <h2 className="mt-2 font-display text-headline font-black uppercase">Torneos abiertos</h2>
            <p className="mt-3 max-w-[16rem] text-sm text-ink/60">
              Entra a un torneo para ver los equipos inscritos y sus nóminas.
            </p>
          </div>
        </div>

        <div className="col-span-12 lg:col-span-9">
          {isLoading && <PageLoader />}
          <ErrorNote error={error} />
          {data && data.length === 0 && (
            <EmptyState title="Todavía no hay torneos">
              Cuando un organizador publique su torneo, aparecerá aquí.
            </EmptyState>
          )}
          <ol className="border-t-2 border-ink">
            {data?.map((t, i) => (
              <li key={t.id}>
                <Link
                  to={`/t/${t.slug}`}
                  className="group relative grid grid-cols-[2.25rem_minmax(0,1fr)_auto] items-center gap-x-3 sm:gap-x-4 gap-y-1 border-b border-ink/20 py-5 pr-2 transition-colors hover:bg-ink/[0.03] sm:grid-cols-[4rem_minmax(0,1fr)_12rem_auto]"
                >
                  <span
                    className="absolute inset-y-0 left-0 w-0 bg-accent transition-all duration-300 ease-[var(--ease-snap)] group-hover:w-1"
                    aria-hidden
                  />
                  <span className="col-start-1 row-start-1 pl-3 font-mono text-sm text-ink/50">{pad(i + 1)}</span>
                  <span className="col-start-2 row-start-1">
                    <span className="block font-display text-3xl font-bold uppercase leading-none break-words transition-transform duration-300 group-hover:translate-x-1 sm:text-4xl">
                      {t.name}
                    </span>
                    <span className="mt-1 block font-mono text-xs text-ink/60">
                      {MODALITY_LABEL[t.modality]} · {t.venue ?? 'Sede por confirmar'}
                    </span>
                  </span>
                  <span className="col-start-2 font-mono text-xs text-ink/60 sm:col-start-3 sm:row-start-1">
                    {FORMAT_LABEL[t.format]}
                    <br />
                    Inicio {formatDate(t.startDate)}
                  </span>
                  <span className="col-start-3 row-start-1 flex items-center justify-end gap-4 sm:col-start-4">
                    <StatusStamp status={t.status} />
                    <span className="hidden font-display text-3xl transition-transform duration-300 group-hover:translate-x-1.5 sm:inline">
                      →
                    </span>
                  </span>
                </Link>
              </li>
            ))}
          </ol>
        </div>
      </section>
    </>
  )
}
