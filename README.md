# Earthquake API

Spring Boot service that fetches recent earthquake events from the USGS GeoJSON feed, filters them, stores them in PostgreSQL, and exposes REST endpoints for sync/query/delete.

## Requirements

- Java 21
- Docker (for PostgreSQL)

## Local setup

1. Start PostgreSQL:

```bash
docker compose up -d postgres
```

2. Run the API:

```bash
./mvnw spring-boot:run
```

3. Run frontend:

```bash
cd frontend
npm install
npm run dev
```

4. Run tests:

```bash
./mvnw test
```

## Database notes

- DB service is defined in `docker-compose.yaml`
- App connection is configured in `src/main/resources/application.properties`
- In development, Hibernate uses `spring.jpa.hibernate.ddl-auto=update`
- Tests use in-memory H2 (`src/test/resources/application.properties`)

## API endpoints

- `POST /api/earthquakes/sync?after=2026-01-01T00:00:00Z`
  - Fetches latest USGS earthquakes, filters (`mag > earthquake.filter.min-magnitude`), optionally filters by `after`, replaces existing DB data.
- `GET /api/earthquakes?after=2026-01-01T00:00:00Z&minMagnitude=3.0`
  - Returns stored earthquakes with optional query filters.
- `DELETE /api/earthquakes/{id}`
  - Deletes one stored earthquake by internal database id.

## Important assumptions

- Only records with valid USGS id, magnitude, and event time are stored.
- Records are replaced on each sync to avoid duplicates across dynamic API refreshes.
- USGS feed URL is configured by `usgs.api.url`.

