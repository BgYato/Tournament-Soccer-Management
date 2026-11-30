# Frontend — Planilla

Vite + React 19 + TypeScript + Tailwind CSS 4 + TanStack Query + React Router.

```bash
npm install
npm run dev      # http://localhost:5173 (proxies /api to http://localhost:8090)
npm run build
npm run lint
```
`VITE_API_TARGET` changes the proxied backend URL.

## Structure
```
src/
├── auth/              session (AuthProvider, useAuth, RequireAuth)
├── components/
│   ├── layout/        PublicLayout, AdminLayout
│   └── ui/            Button, Field, Feedback, StatusStamp, TeamBadge, SectionHeading
├── features/
│   ├── public/        HomePage, TournamentPage, TeamPage
│   ├── auth/          LoginPage
│   └── admin/         DashboardPage, TournamentAdminPage, TeamAdminPage, UsersPage
├── lib/               api client, query hooks, types, labels
└── styles/index.css   design tokens
```

## Session
- The access token (15 min) lives only in memory.
- The refresh token is an `httpOnly` + `SameSite=Strict` cookie scoped to `/api/auth`; JavaScript never sees it.
- On page load the app calls `/api/auth/refresh` to restore the session; any 401 triggers one silent refresh and a retry.

## Design system: "planilla de árbitro"
Editorial sports print: the printed match sheet, the scoreboard and the sports page.

| Token | Value | Use |
|---|---|---|
| `paper` | `#F1EEE4` | Dominant background |
| `ink` | `#121212` | Text, rules, borders (tints are ink at an opacity) |
| `accent` | `#FF4F1A` | Only what is live or primary: tournament "en juego", main CTA, focus, errors |

- **Type**: *Big Shoulders Display* (titles, numbers, scoreboards), *IBM Plex Sans* (reading), *IBM Plex Mono* (labels, data).
  Marked scale: `text-mega` / `text-giant` / `text-headline` with tight leading against a 15px body.
- **Layout**: 12-column grid, asymmetric splits (9/3, 8/4, 3/9), numbered sections (`01 —`) like the boxes of a form; no rows of identical cards.
- **Motion**: content rises in on route change, status stamps "press" in, accent bar and arrows slide on row hover,
  the primary button lifts its hard shadow. Everything is disabled under `prefers-reduced-motion`.
