# DevPilot

**Chat with your GitHub repositories.** Sign in with GitHub, sync your repos, index the code into a vector database, and ask questions about your codebase in natural language.

> **Status:** Login, repo sync, dashboard, and the indexing pipeline are working. The streaming chat UI is in progress.

## Features

- **GitHub OAuth2 login** with Spring Security. The browser only holds a session cookie; the GitHub access token is stored encrypted in the database.
- **Repository sync** from the GitHub REST API (pagination, owner/collaborator/org repos).
- **Asynchronous indexing pipeline**: fetch file tree, filter files, split into token-based chunks, generate embeddings, store in pgvector.
- **Live progress tracking**: indexing runs on a dedicated thread pool, and the frontend polls status and shows a progress bar.
- **RAG retrieval**: similarity search scoped to a single repository, with file-path citations.
- **Per-user isolation**: every repo and chat session is checked against the owner's ID.
- **Dashboard** with search, status and visibility filters, light/dark theme, and protected routes.

## Architecture

```
Next.js (3000)  ──cookie──▶  Spring Boot (8080)  ──▶  GitHub API
                                   │
                                   ├──▶ Postgres + pgvector (Docker, 5433)
                                   ├──▶ Gemini (embeddings)
                                   └──▶ Groq (chat, OpenAI-compatible)
```

**Login flow:** frontend link → `/oauth2/authorization/github` → GitHub → callback with one-time code → backend exchanges code for token → user upserted (token encrypted) → session created → redirect to `/auth/callback` → frontend calls `/api/auth/me`.

**Indexing flow:** `POST /api/repos/{id}/index` marks the repo `INDEXING` and returns `202`. A background worker fetches the tree, filters files, chunks them, embeds in batches, and stores vectors with repo metadata. Status moves to `READY` or `FAILED`.

## Tech Stack

| Layer | Tech |
|---|---|
| Frontend | Next.js, TypeScript, Tailwind CSS, shadcn/ui, TanStack Query |
| Backend | Java 21, Spring Boot, Spring Security (OAuth2), Spring Data JPA, Spring AI |
| Database | PostgreSQL with pgvector (Docker Compose) |
| AI | Gemini embeddings, Groq chat model (via OpenAI-compatible client) |

## Getting Started

### Prerequisites

- Java 21+, Maven
- Node.js 20+
- Docker
- A GitHub OAuth App (callback URL: `http://localhost:8080/login/oauth2/code/github`)
- API keys for Gemini and Groq

### 1. Start the database

```bash
cp .env.example .env        # set POSTGRES_PASSWORD
docker compose up -d
docker exec -it devpilot-postgres psql -U postgres -d devpilot -c "\dx"   # should list "vector"
```

### 2. Run the backend

Set these environment variables (never commit real values):

```
DB_PASSWORD=
GITHUB_CLIENT_ID=
GITHUB_CLIENT_SECRET=
GEMINI_API_KEY=
GROQ_API_KEY=
TOKEN_ENCRYPTOR_PASSWORD=     # long random string
TOKEN_ENCRYPTOR_SALT=         # hex string, e.g. openssl rand -hex 16
```

```bash
cd backend
mvn spring-boot:run
```

> The pgvector `dimensions` setting must match your embedding model's output size.

### 3. Run the frontend

```bash
cd frontend
echo "NEXT_PUBLIC_API_BASE_URL=http://localhost:8080" > .env.local
npm install
npm run dev
```

Open http://localhost:3000 and sign in with GitHub.

## API Overview

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/auth/me` | Current logged-in user |
| POST | `/api/auth/logout` | End session |
| GET | `/api/repos?refresh=` | List repos (optionally sync from GitHub) |
| GET | `/api/repos/{id}` | Single repo |
| POST | `/api/repos/{id}/index` | Start background indexing |
| GET | `/api/repos/{id}/status` | Indexing progress |
| POST | `/api/chat/sessions` | Create chat session |
| GET | `/api/chat/sessions?repositoryId=` | List sessions for a repo |
| GET | `/api/chat/sessions/{id}` | Messages in a session |
| POST | `/api/chat/sessions/{id}/messages` | Ask a question (SSE stream) |

## Security Notes

- GitHub tokens are encrypted before storage (Spring Security `TextEncryptor`).
- Repository access always goes through an owner check (`findByIdAndUserId`).
- Secrets are read from environment variables only.
- Known gaps for production: CSRF is disabled for development, and sessions are in memory (use Spring Session with JDBC or Redis when deploying).

## Roadmap

- [ ] Streaming chat UI with file citations
- [ ] Line-range metadata in chunks for precise citations
- [ ] Retry with backoff for embedding rate limits
- [ ] Hybrid search (vector + keyword) and reranking
- [ ] Re-sync on push using GitHub webhooks
- [ ] Flyway migrations and Spring Session
- [ ] Deployment (Vercel + Render + hosted Postgres)

## License

MIT
