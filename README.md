# Kociarnia.fun

Welcome to **Kociarnia**, my personal digital workshop! This repository is a monorepo housing a collection of web-based
projects, serving as a central hub and navigator for my applications, ranging from simple tools to complex, real-time
gaming systems.

The project is hosted and available at [kociarnia.fun](https://kociarnia.fun/).

## What’s in this repo?

### Backend (`backend/`)

The backend is a multi-module Maven project built with **Java 21** and **Spring Boot 4.1.0-M1**.

#### Modules

- **`runner`** – application entry point and shared backend configuration
- **`core`** – security, JWT auth, Google OAuth, user/session infrastructure, and shared backend plumbing
- **`chaos-chess`** – real-time game logic, lobby/game orchestration, WebSocket support, timers, and variant handling
- **`daily-cat`** – cat image content management and workflow, including upload, approval, likes, reports, and views

#### Backend highlights

- JWT-based access and refresh token handling
- Optional Google OAuth login
- PostgreSQL + Flyway migrations
- Swagger/OpenAPI documentation via Springdoc
- File storage with **local storage** and **S3-compatible** support
- Cat image workflow support: upload, approval, likes, reports, views, skip/featured flows
- ChaosChess support for seeded boards, board variants, team timers, lobby state, undo/resign flows, and online counters

### Frontend (`frontend/`)

The frontend is an **Angular 21** application with **SSR**, **Transloco** i18n, and **Tailwind CSS 4**.

#### Main routes

- `/` – home page
- `/login` and `/login/callback` – authentication flow
- `/daily-cat` – Daily Cat hub
- `/daily-cat/todays-cat` – today’s cat
- `/daily-cat/favourites` – saved cats for authenticated users
- `/daily-cat/upload-cat` – cat upload for authenticated users
- `/chaos-chess` – ChaosChess menu
- `/chaos-chess/lobby/:id` – lobby view
- `/chaos-chess/game/:id` – game view

#### Frontend highlights

- Route guards for authenticated and unauthenticated flows
- Header/title management across the main app shell
- Responsive UI with lighter animations and Tailwind styling
- SSR build output served behind Nginx reverse proxy
- Multi-language support with runtime translations (English and Polish)

### Reverse proxy (`nginx/`)

The Nginx configuration serves as a reverse proxy for the frontend SSR server and the backend, handling:

- proxying the frontend through the Node SSR server
- proxying API requests to the backend
- handling local and production routing configuration
- loading the production SSL configuration when deployed with `docker-compose.prod.yml`

## Featured projects

### ChaosChess

ChaosChess is the main real-time game experience in the monorepo.

- Multiple board variants and seeded board support
- Team-based game flow, including non-standard player counts
- Live lobby/game synchronization with WebSockets
- Timers, online counters, undo requests, resign voting, and game state management
- Mobile-friendly layout with continuous UI improvements

### Daily Cat

Daily Cat is the cat content module focused on browsing and contributing cat images.

- Daily featured cat content
- Upload flow for authenticated users
- Likes, reports, views, and approval workflow
- Favourite cats list for signed-in users
- Backend storage support for local and S3-compatible buckets

## Authentication

Authentication currently supports:

- JWT access + refresh tokens
- Optional Google OAuth login
- Auth-aware frontend route guards and callback handling

If Google OAuth is not configured, leave the Google-related environment variables empty in `.env` / `.env.prod`.

## Tech stack

| Layer    | Technologies                                                                               |
|:---------|:-------------------------------------------------------------------------------------------|
| Backend  | Java 21, Spring Boot 4.1.0-M1, Spring Security, JWT, Flyway, PostgreSQL, Springdoc/OpenAPI |
| Frontend | Angular 21, TypeScript, RxJS, SSR, Transloco, Tailwind CSS 4                               |
| Realtime | WebSockets                                                                                 |
| Storage  | Local filesystem, S3-compatible storage                                                    |
| DevOps   | Docker, Docker Compose, Nginx                                                              |

## API documentation

The backend exposes Swagger/OpenAPI endpoints under the API context path.

- Swagger UI: `http://localhost:8080/api/swagger-ui`
- OpenAPI JSON: `http://localhost:8080/api/api-docs`

## Local development

### Prerequisites

- Docker
- Docker Compose

If you need Docker Desktop, install it from [docker.com](https://docs.docker.com/get-started/get-docker/).

### Setup

1. Copy the example environment file:

```bash
cp .env.example .env
```

2. Fill in the required values in `.env`.

Common optional integrations:

- Google OAuth (`GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`, `GOOGLE_REDIRECT_URI`)
- S3-compatible storage (`AWS_ACCESS_KEY`, `AWS_SECRET_KEY`, `AWS_REGION`, `AWS_ENDPOINT`)

### Run locally

```bash
docker-compose up --build
```

### Production-style compose

For the production stack, use the production compose file and `.env.prod`:

```bash
docker-compose -f docker-compose.prod.yml --env-file .env.prod up -d --build
```

Notes:

- production uses an external PostgreSQL volume named `kociarnia_postgres_data`
- the production Nginx config expects certificates mounted at `/etc/ssl/kociarnia-certs`

## Access points

| Component   | URL                         |
|:------------|:----------------------------|
| Frontend    | `http://localhost`          |
| Backend API | `http://localhost:8080/api` |

---

*Created by Damian Fryc*
