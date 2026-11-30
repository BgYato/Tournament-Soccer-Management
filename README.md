# Tournament Soccer Management

Gestión de torneos de barrio (banquitas, microfútbol, fútbol 5/7/11): equipos, jugadores, fixture, resultados, tabla de posiciones y goleadores.

## Stack
- **backend/**: Spring Boot 4 (Java 21), Spring Security con JWT (HS256) y refresh tokens, Spring Data JPA, Flyway, MySQL 8.4
- **frontend/**: Vite + React + TypeScript + Tailwind 4 + TanStack Query (ver `frontend/README.md`)
- **docker-compose.yml**: MySQL + backend

## Arranque rápido (Docker)
```bash
cp .env.example .env        # opcional: ajusta credenciales y JWT_SECRET
docker compose up -d --build
curl http://localhost:8090/actuator/health
```
Al arrancar se crea el primer **SUPERADMIN** con `SUPERADMIN_EMAIL` / `SUPERADMIN_PASSWORD`
(por defecto `admin@tournament.local` / `admin12345`, solo para desarrollo).

Frontend en desarrollo (con el backend arriba):
```bash
cd frontend && npm install && npm run dev   # http://localhost:5173
```

## Desarrollo local del backend (sin Docker para la app)
```bash
docker compose up -d db
cd backend
SUPERADMIN_EMAIL=admin@tournament.local SUPERADMIN_PASSWORD=admin12345 ./mvnw spring-boot:run
./mvnw test                 # tests de integración con H2 en modo MySQL
```

## Roles
| Rol | Permisos |
|---|---|
| `SUPERADMIN` | Gestiona usuarios (crea/desactiva organizadores) y todos los torneos |
| `ORGANIZER` | Crea torneos y gestiona solo los suyos |
| Público | Consulta torneos publicados (`/api/public/**`), sin login |

## API
| Método | Ruta | Acceso |
|---|---|---|
| POST | `/api/auth/login` | Público. Devuelve `accessToken` (15 min) y deja el refresh token (7 días) en una cookie `httpOnly` |
| POST | `/api/auth/refresh` | Público (usa la cookie). Rota el refresh token |
| POST | `/api/auth/logout` | Público (usa la cookie). Revoca la sesión y borra la cookie |
| GET | `/api/auth/me` | Autenticado |
| GET/POST/PATCH/PUT | `/api/admin/users`, `/api/admin/users/organizers`, `/api/admin/users/{id}`, `/api/admin/users/{id}/password` | SUPERADMIN |
| GET/POST/PATCH/DELETE | `/api/tournaments`, `/api/tournaments/{id}` | SUPERADMIN / ORGANIZER (dueño) |
| GET/POST/PATCH/DELETE | `/api/tournaments/{id}/teams[/{teamId}]` | SUPERADMIN / ORGANIZER (dueño) |
| GET/POST/PATCH/DELETE | `/api/tournaments/{id}/teams/{teamId}/players[/{playerId}]` | SUPERADMIN / ORGANIZER (dueño) |
| GET | `/api/public/tournaments`, `/api/public/tournaments/{slug}` | Público (excluye borradores) |
| GET | `/api/public/tournaments/{slug}/teams[/{teamId}]` | Público, sin documentos ni teléfonos |

### Reglas de equipos y jugadores
- Equipos: nombre único por torneo; solo se inscriben o retiran en *Borrador* o *Inscripciones*.
- Jugadores: camiseta única por equipo (0–99) y una persona (documento) en un solo equipo por torneo.
  Las nóminas se editan hasta que el torneo está *Finalizado*. Se pueden dar de baja sin borrarlos.

Los errores siguen el formato `ErrorInfo`: `{ code, timestamp, description, exception, fields? }`.

## Estructura del backend
```
com.bgyato.tournament_soccer
├── commons/constants/security   constantes (claims, rutas públicas)
├── config                       Security, JWT, propiedades, seed del superadmin
├── controllers                  REST controllers
├── exceptions                   ErrorInfo, advice, excepciones de negocio
├── models/{dto,entities,enums}
├── repositories                 I*Repository (Spring Data)
├── security                     usuario autenticado, respuestas 401/403
└── services/{interfaces,impl}   I*Service + *ServiceImpl
```
