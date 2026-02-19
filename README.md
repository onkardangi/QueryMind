# QueryMind

AI-powered natural language database explorer — ask questions in plain English, get SQL, results, charts, and explanations.

![QueryMind Demo](docs/demo.png)

## Architecture

```
User → React Frontend → Spring Boot API → ┬→ Claude API (SQL generation + explanation)
                                           ├→ PostgreSQL App DB (users, connections, history)
                                           └→ User's PostgreSQL DB (query execution)
```

## Key Engineering Decisions

- **PostgreSQL-only** — depth over breadth. Leverages `information_schema`, `pg_stats`, `pg_class.reltuples` for rich schema introspection that generic multi-DB tools can't match.
- **Two-layer SQL safety** — `SqlValidationService` blocks destructive keywords and patterns at the application level. HikariCP pools are configured `readOnly=true` so PostgreSQL itself rejects writes even if validation has a gap. Defence in depth.
- **Schema context window strategy** — for databases with 40+ tables, relevance scoring (keyword overlap between table/column names and the user's query) selects the most useful tables to fit within Claude's context window.
- **AES-256-GCM credential encryption** — stored database passwords are encrypted at rest with a server-side key, never stored in plaintext.

## Local Setup

1. Clone the repository:
   ```bash
   git clone https://github.com/your-username/querymind.git
   cd querymind
   ```

2. Copy and fill environment variables:
   ```bash
   cp .env.example .env
   # Edit .env with your values
   ```

3. Start infrastructure:
   ```bash
   docker-compose up -d
   ```

4. Run the backend:
   ```bash
   cd backend
   ./mvnw spring-boot:run -Dspring-boot.run.profiles=local
   ```

5. Run the frontend:
   ```bash
   cd frontend
   npm install
   npm run dev
   ```

The frontend runs at `http://localhost:5173` and the backend at `http://localhost:8080`.

## Environment Variables

| Variable | Description | How to generate |
|---|---|---|
| `CLAUDE_API_KEY` | Anthropic API key | Get from [console.anthropic.com](https://console.anthropic.com) |
| `JWT_SECRET` | JWT signing secret (64 hex chars) | `openssl rand -hex 32` |
| `ENCRYPTION_KEY` | AES-256 key for DB password encryption | `openssl rand -hex 32` |

## API Reference

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login |
| GET | `/api/auth/me` | Get current user |
| GET | `/api/connections` | List connections |
| POST | `/api/connections` | Create connection |
| POST | `/api/connections/{id}/test` | Test connection |
| DELETE | `/api/connections/{id}` | Delete connection |
| POST | `/api/queries` | Execute NL query |
| GET | `/api/queries` | Query history |

## Roadmap

- MySQL support
- Saved queries and favorites
- CSV/Excel export
- Team sharing and collaboration
- Query suggestions based on schema
- Cost tracking dashboard for Claude API usage
