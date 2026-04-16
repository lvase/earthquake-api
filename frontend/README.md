# Frontend (React)

Minimal UI for viewing and syncing earthquakes from the Spring Boot backend.

## Prerequisites

- Node.js 20+
- Backend running on `http://localhost:8080`

## Run

```bash
cd frontend
npm install
npm start
```

Open `http://localhost:3000`.

The React dev server proxies `/api/*` requests to `http://localhost:8080`.

## Build

```bash
cd frontend
npm run build
```

## Features

- Sync earthquakes (`POST /api/earthquakes/sync`)
- Filter by `after` and `minMagnitude` (`GET /api/earthquakes`)
- Show table with magnitude, place, time and coordinates
- Delete earthquake by id (`DELETE /api/earthquakes/{id}`)

