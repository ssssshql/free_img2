# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Development commands

### Frontend

```bash
cd frontend
pnpm install
pnpm dev
pnpm build
pnpm preview
```

The Vite dev server runs on `http://localhost:5173` and proxies `/api` to `http://localhost:8080`.

### Backend

```bash
cd backend
mvn spring-boot:run
mvn clean package
mvn test
```

Run one backend test class or method with Maven Surefire syntax:

```bash
cd backend
mvn -Dtest=ClassName test
mvn -Dtest=ClassName#methodName test
```

The repository currently has no frontend test script and no committed test files.

### Database and Docker

```bash
mysql -u root -p < backend/src/main/resources/schema.sql
cp .env.example .env
docker compose up -d --build
docker compose config
```

`docker-compose.yml` starts `webchat2api`, the Spring Boot backend, and an Nginx-served frontend. Runtime values come from `.env`; `.env.example` documents the supported variables.

## High-level architecture

FreeImg2 is a Vue 3 + Spring Boot AI image generation app. The frontend is a Vite single-page app under `frontend/`; the backend is a Java 21 Spring Boot service under `backend/`; MySQL stores users, image records, tasks, prompt templates, invite codes, site config, likes, and daily usage; Redis backs Sa-Token sessions.

### Frontend flow

- `frontend/src/router/index.js` defines the main routes and enforces `meta.auth`, `meta.guest`, and `meta.admin` using the Pinia user store.
- `frontend/src/stores/user.js` owns login state. It stores the Sa-Token token in `localStorage`, fetches `/api/auth/me`, and exposes `isAdmin` for admin route gating.
- `frontend/src/utils/request.js` centralizes Axios behavior. It uses `baseURL: '/api'`, attaches the `Authorization` header from `localStorage`, unwraps the backend `Result` envelope, and redirects to `/login` on auth expiry.
- API modules in `frontend/src/api/` map view actions to backend endpoints. Views are mostly organized by route: generation, gallery/resources, templates, chat, auth, and admin.
- Cloudflare Turnstile is optional. Login/Register read `import.meta.env.VITE_TURNSTILE_SITE_KEY`; if it is empty, the widget is not loaded.

### Backend flow

- Controllers in `backend/src/main/java/com/freeimg/controller/` expose `/api/**` endpoints and delegate to services. `SaTokenConfig` protects all endpoints except auth login/register and public gallery/ranking/template/proxy routes.
- `UserServiceImpl` handles registration/login. The first registered user becomes an approved `admin`; later users are pending unless they use a valid invite code.
- Admin-only operations use Sa-Token role checks; roles come from `StpInterfaceImpl`, which maps the persisted `user.role` to `admin` or `user`.
- Persistence uses MyBatis-Plus mapper interfaces and entity classes. `schema.sql` is the source for the initial database shape.

### Image generation pipeline

- `ImageController` creates generation/edit tasks through `ImageServiceImpl`.
- `ImageServiceImpl` checks the per-user daily limit, inserts a `generation_task`, then dispatches work to `ImageTaskWorker`.
- `ImageTaskWorker` runs asynchronously via the `imageTaskExecutor`, calls `ThirdPartyApiService`, creates one or more `image_record` rows, stores multi-image URLs as JSON on the task, marks task status, and increments daily usage after success.
- `ThirdPartyApiServiceImpl` calls an OpenAI-compatible image API using the configured `freeimg.api.base-url` and `freeimg.api.api-key`. Generated image URLs can be rewritten to `freeimg.image.base-url` before being stored.

### Chat pipeline

- `ChatController` returns an `SseEmitter` for `/api/chat/stream`.
- `ChatServiceImpl` builds a LangChain4j OpenAI-compatible streaming model from the same API base URL/key, loads `chat_model` from the `site_config` table with a fallback of `grok-4.3`, and streams partial responses to the browser as SSE events.

### Configuration notes

- Backend defaults live in `backend/src/main/resources/application.yml`, but deployment should prefer environment variables from `.env`/Compose.
- The frontend fetches `TURNSTILE_SITE_KEY` at runtime from `/api/auth/turnstile-site-key`; the backend reads it from the `TURNSTILE_SITE_KEY` environment variable. Changing this value does not require rebuilding the frontend image.
- Static generated images are served by the frontend Nginx container from the `IMAGE_DATA_DIR` volume at `/images/`.
