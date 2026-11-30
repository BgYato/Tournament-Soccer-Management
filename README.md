# Tournament Soccer Management

Gestión de torneos de barrio (banquitas, microfútbol, fútbol 5/7): equipos, jugadores, fixture, resultados, tabla de posiciones y goleadores.

## Stack
- **backend/** — Spring Boot (Java 21), Spring Data JPA, Flyway, PostgreSQL
- **frontend/** — Vite + React + TypeScript
- **docker-compose.yml** — PostgreSQL local

## Desarrollo
```bash
docker compose up -d db          # base de datos
cd backend && ./mvnw spring-boot:run
cd frontend && npm install && npm run dev
```
