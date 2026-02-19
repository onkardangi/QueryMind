# QueryMind — Claude Code Kickoff Prompt
### Stack: Kotlin + Spring Boot 3 · Maven · React + TypeScript · PostgreSQL

> Paste everything inside the prompt block below directly into Claude Code to scaffold the full project.

---

```
You are helping me build QueryMind — a full-stack AI-powered natural language database explorer.
Developers and non-technical users connect a PostgreSQL database, ask questions in plain English,
and get back the generated SQL, query results, auto-rendered charts, and an AI explanation of
the findings. This is a portfolio project and must reflect production-grade engineering decisions.

## Project Overview

- **Name:** QueryMind
- **Stack:** Kotlin + Spring Boot 3 (backend), React + TypeScript + Vite (frontend), monorepo
- **Build tool:** Maven (pom.xml)
- **AI:** Anthropic Claude API (model: claude-sonnet-4-5-20250929)
- **Target database:** PostgreSQL only (deep integration, not generic multi-DB)
- **Auth:** JWT-based (Spring Security)
- **App database:** PostgreSQL (separate instance from user-connected DBs)
- **Containerization:** Docker + docker-compose

---

## Monorepo Directory Structure

Scaffold exactly this structure:

querymind/
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── kotlin/com/querymind/
│       │   │   ├── QueryMindApplication.kt
│       │   │   ├── config/
│       │   │   │   ├── SecurityConfig.kt
│       │   │   │   ├── CorsConfig.kt
│       │   │   │   └── ClaudeConfig.kt
│       │   │   ├── controller/
│       │   │   │   ├── AuthController.kt
│       │   │   │   ├── ConnectionController.kt
│       │   │   │   └── QueryController.kt
│       │   │   ├── service/
│       │   │   │   ├── AuthService.kt
│       │   │   │   ├── ConnectionService.kt
│       │   │   │   ├── SchemaService.kt
│       │   │   │   ├── ClaudeService.kt
│       │   │   │   ├── SqlValidationService.kt
│       │   │   │   ├── QueryExecutionService.kt
│       │   │   │   └── VisualizationService.kt
│       │   │   ├── repository/
│       │   │   │   ├── UserRepository.kt
│       │   │   │   ├── ConnectionRepository.kt
│       │   │   │   └── QueryHistoryRepository.kt
│       │   │   ├── model/
│       │   │   │   ├── User.kt
│       │   │   │   ├── DatabaseConnection.kt
│       │   │   │   ├── QueryHistory.kt
│       │   │   │   └── dto/
│       │   │   │       ├── AuthDTOs.kt
│       │   │   │       ├── ConnectionDTOs.kt
│       │   │   │       └── QueryDTOs.kt
│       │   │   ├── security/
│       │   │   │   ├── JwtTokenProvider.kt
│       │   │   │   └── JwtAuthenticationFilter.kt
│       │   │   └── exception/
│       │   │       ├── GlobalExceptionHandler.kt
│       │   │       └── QueryMindExceptions.kt
│       │   └── resources/
│       │       ├── application.yml
│       │       ├── application-local.yml
│       │       └── db/migration/
│       │           ├── V1__create_users.sql
│       │           ├── V2__create_connections.sql
│       │           └── V3__create_query_history.sql
│       └── test/
│           └── kotlin/com/querymind/
│               ├── service/
│               │   ├── SqlValidationServiceTest.kt
│               │   └── SchemaServiceTest.kt
│               └── controller/
│                   └── QueryControllerTest.kt
├── frontend/
│   ├── package.json
│   ├── tsconfig.json
│   ├── vite.config.ts
│   ├── index.html
│   └── src/
│       ├── main.tsx
│       ├── App.tsx
│       ├── api/
│       │   ├── client.ts
│       │   ├── auth.ts
│       │   ├── connections.ts
│       │   └── queries.ts
│       ├── components/
│       │   ├── layout/
│       │   │   ├── Sidebar.tsx
│       │   │   └── TopBar.tsx
│       │   ├── chat/
│       │   │   ├── ChatInterface.tsx
│       │   │   ├── MessageBubble.tsx
│       │   │   └── QueryResult.tsx
│       │   ├── charts/
│       │   │   └── SmartChart.tsx
│       │   └── connections/
│       │       ├── ConnectionForm.tsx
│       │       └── ConnectionCard.tsx
│       ├── hooks/
│       │   ├── useQuery.ts
│       │   └── useConnections.ts
│       ├── store/
│       │   ├── authStore.ts
│       │   └── connectionStore.ts
│       ├── types/
│       │   └── index.ts
│       └── pages/
│           ├── LoginPage.tsx
│           ├── DashboardPage.tsx
│           └── ConnectionsPage.tsx
├── docker-compose.yml
├── docker-compose.dev.yml
├── .env.example
├── .gitignore
└── README.md


---

## Backend: pom.xml

Generate a complete Maven pom.xml with these dependencies:

- spring-boot-starter-web
- spring-boot-starter-webflux          (for Claude HTTP client)
- spring-boot-starter-data-jpa
- spring-boot-starter-security
- spring-boot-starter-validation
- postgresql driver (runtime)
- flyway-core
- flyway-database-postgresql
- HikariCP
- jjwt-api 0.12.x
- jjwt-impl (runtime)
- jjwt-jackson (runtime)
- jackson-module-kotlin
- kotlin-reflect
- kotlin-stdlib-jdk8
- spring-boot-starter-test
- mockito-kotlin 3.x
- testcontainers-postgresql
- spring-boot-configuration-processor (optional)

Set Java version to 21, Kotlin version to 1.9.x, Spring Boot parent to 3.2.x.
Include the kotlin-maven-plugin and kotlin-allopen plugin configured for Spring.

---

## application.yml

spring:
  datasource:
    url: ${SPRING_DATASOURCE_URL:jdbc:postgresql://localhost:5433/querymind}
    username: ${SPRING_DATASOURCE_USERNAME:querymind}
    password: ${SPRING_DATASOURCE_PASSWORD:querymind_local}
    driver-class-name: org.postgresql.Driver
  jpa:
    hibernate:
      ddl-auto: validate
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: true
    show-sql: false
  flyway:
    enabled: true
    locations: classpath:db/migration

claude:
  api:
    key: ${CLAUDE_API_KEY}
    base-url: https://api.anthropic.com
    model: claude-sonnet-4-5-20250929
    max-tokens: 2048

security:
  jwt:
    secret: ${JWT_SECRET}
    expiration-ms: 86400000

encryption:
  key: ${ENCRYPTION_KEY}

server:
  port: 8080


---

## Flyway Migrations

### V1__create_users.sql
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_users_email ON users(email);


### V2__create_connections.sql
CREATE TABLE database_connections (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    host VARCHAR(255) NOT NULL,
    port INTEGER NOT NULL DEFAULT 5432,
    database_name VARCHAR(255) NOT NULL,
    db_username VARCHAR(255) NOT NULL,
    encrypted_password TEXT NOT NULL,
    ssl_enabled BOOLEAN NOT NULL DEFAULT false,
    is_active BOOLEAN NOT NULL DEFAULT true,
    last_tested_at TIMESTAMP WITH TIME ZONE,
    last_test_success BOOLEAN,
    last_test_latency_ms INTEGER,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_connections_user_id ON database_connections(user_id);


### V3__create_query_history.sql
CREATE TABLE query_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    connection_id UUID NOT NULL REFERENCES database_connections(id) ON DELETE CASCADE,
    natural_language_query TEXT NOT NULL,
    generated_sql TEXT NOT NULL,
    sql_was_modified BOOLEAN NOT NULL DEFAULT false,
    execution_status VARCHAR(50) NOT NULL,
    row_count INTEGER,
    execution_time_ms INTEGER,
    error_message TEXT,
    ai_explanation TEXT,
    chart_type VARCHAR(50),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_query_history_user_id ON query_history(user_id);
CREATE INDEX idx_query_history_connection_id ON query_history(connection_id);
CREATE INDEX idx_query_history_created_at ON query_history(created_at DESC);


---

## Core Service Implementations

### SqlValidationService.kt — IMPLEMENT IN FULL

This is the safety layer between AI-generated SQL and execution.
It is also the #1 interview talking point so implement it carefully.

companion object {
    // Destructive DML and DDL — block entirely
    private val BLOCKED_KEYWORDS = setOf(
        "DROP", "DELETE", "TRUNCATE", "UPDATE", "INSERT", "ALTER",
        "CREATE", "REPLACE", "MERGE", "UPSERT", "GRANT", "REVOKE",
        "EXEC", "EXECUTE", "CALL"
    )

    // PostgreSQL-specific dangerous patterns
    private val BLOCKED_PATTERNS = listOf(
        Regex("""--"""),
        Regex("""/\*"""),
        Regex("""\bpg_read_file\b""", RegexOption.IGNORE_CASE),
        Regex("""\bpg_ls_dir\b""", RegexOption.IGNORE_CASE),
        Regex("""\bCOPY\b""", RegexOption.IGNORE_CASE),
        Regex("""\bpg_sleep\b""", RegexOption.IGNORE_CASE)
    )

    private const val MAX_QUERY_LENGTH = 5000
}

data class ValidationResult(
    val isValid: Boolean,
    val blockedReason: String? = null,
    val sanitizedQuery: String? = null
)

Validation rules:
1. Length check — reject if over MAX_QUERY_LENGTH
2. Must start with SELECT after stripping whitespace
3. No blocked keywords as whole words (use \b word boundaries, case-insensitive)
4. No blocked regex patterns
5. No multiple statements (reject semicolons anywhere except trailing)
Return ValidationResult with specific blockedReason per failure type.
If valid, return sanitizedQuery with normalized whitespace.

Write full test coverage in SqlValidationServiceTest.kt:
- Valid SELECT queries pass
- Each blocked keyword is rejected
- Keywords inside string literals are handled correctly
- Multi-statement queries are rejected
- Comment injection attempts are rejected


### SchemaService.kt — IMPLEMENT IN FULL

Uses PostgreSQL's information_schema for rich schema introspection.
This is where QueryMind's PostgreSQL-specific advantage shines.

Query these sources:
- information_schema.tables — get all user tables
- information_schema.columns — column names, types, nullability
- information_schema.table_constraints + key_column_usage — PKs and FKs
- pg_class.reltuples — estimated row counts (faster than COUNT(*))
- For each table: SELECT DISTINCT {col} LIMIT 3 for sample values per column

data class ColumnInfo(
    val name: String,
    val dataType: String,
    val isNullable: Boolean,
    val isPrimaryKey: Boolean,
    val isForeignKey: Boolean,
    val referencesTable: String?,
    val referencesColumn: String?,
    val sampleValues: List<String>
)

data class TableSchema(
    val tableName: String,
    val columns: List<ColumnInfo>,
    val estimatedRowCount: Long
)

formatForPrompt() returns compact string like:
TABLE orders (id UUID PK, user_id UUID FK->users.id, total NUMERIC, created_at TIMESTAMPTZ) ~15000 rows

Limit to 40 most relevant tables. If schema has more than 40 tables,
score relevance by counting keyword overlaps between table/column names
and the user's NL query string.

fun getSchema(dataSource: DataSource): List<TableSchema>
fun formatForPrompt(tables: List<TableSchema>, userQuery: String): String


### ClaudeService.kt — IMPLEMENT IN FULL

Two-step Claude interaction using Spring WebClient (not RestTemplate).

Step 1 — SQL Generation system prompt:
"You are an expert PostgreSQL analyst. Generate a single, safe SELECT query
based on the user's question and the database schema provided.

Rules:
- Return ONLY the SQL query — no explanation, no markdown, no backticks
- Only use SELECT statements
- Use proper PostgreSQL syntax and functions
- Use meaningful column aliases for clarity
- Add LIMIT 500 if the query could return unbounded rows
- Use CTEs for complex queries to improve readability

Database Schema:
{schema}"

Step 2 — Result Explanation system prompt (called after successful execution):
"You are a helpful data analyst. Given the user's original question, the SQL
that ran, and a preview of the results, write a clear 2-3 sentence explanation
of what the data shows. Be specific — include actual numbers, trends, or
notable findings. Avoid restating the question.

Question: {nlQuery}
SQL: {sql}
Result preview (first 5 rows): {resultPreview}
Total rows returned: {rowCount}"

Use Spring WebFlux WebClient. Headers: x-api-key, anthropic-version: 2023-06-01.
Handle WebClientResponseException and wrap in ClaudeApiException.
Log token usage from response for cost monitoring.

suspend fun generateSql(schema: String, userQuery: String): String
suspend fun explainResults(nlQuery: String, sql: String, resultPreview: String, rowCount: Int): String


### ConnectionService.kt — IMPLEMENT IN FULL

Maintain ConcurrentHashMap<UUID, HikariDataSource> as the pool registry.

Each pool config:
- maximumPoolSize = 3
- connectionTimeout = 5000ms
- readOnly = TRUE  ← enforce at JDBC level, not just SQL validation
- minimumIdle = 1

This two-layer safety (SQL validation + read-only JDBC) is your
"defence in depth" story for interviews. Even if validation failed,
PostgreSQL would reject writes at the connection level.

On getOrCreatePool(): decrypt password, build HikariConfig, create pool
On testConnection(): run SELECT 1, measure latency
On save(): encrypt password with AES-256-GCM before persisting
On delete(): close and evict pool, then delete from DB
Scheduled cleanup: @Scheduled(fixedDelay=1800000) close idle pools


### VisualizationService.kt

Infer best chart type from result shape:
- STAT  → exactly 1 row, 1 numeric column
- BAR   → 2 columns: text + numeric, up to 20 rows
- LINE  → 2 columns: date/timestamp + numeric
- PIE   → 2 columns: text + numeric, row count <= 8,
          values are percentages or parts of a whole
- TABLE → everything else, or row count exceeds limits above

enum class ChartType { BAR, LINE, PIE, STAT, TABLE }

fun inferChartType(columns: List<ColumnMeta>, rows: List<List<Any?>>, rowCount: Int): ChartType


---

## API Contracts

### Auth — /api/auth
POST /register   { email, password, name }     → { token, user: { id, email, name } }
POST /login      { email, password }           → { token, user: { id, email, name } }
GET  /me                                       → { id, email, name, createdAt }

### Connections — /api/connections (all require Bearer token)
GET    /               → List<ConnectionDTO>
POST   /               { name, host, port, databaseName, username, password, sslEnabled } → ConnectionDTO
POST   /{id}/test      → { success, latencyMs, error? }
DELETE /{id}           → 204 No Content

### Queries — /api/queries (all require Bearer token)
POST /
  Body:     { connectionId: UUID, naturalLanguageQuery: string }
  Response: {
    id, naturalLanguageQuery, generatedSql,
    executionStatus: "SUCCESS" | "FAILED" | "BLOCKED",
    rowCount, executionTimeMs,
    columns: [{ name, type }],
    rows: any[][],           // max 500 rows
    aiExplanation,
    chartType: "BAR" | "LINE" | "PIE" | "STAT" | "TABLE",
    blockedReason?,
    errorMessage?,
    createdAt
  }

GET /?connectionId={uuid}&page=0&size=20  → Page<QueryHistoryDTO>


---

## Frontend Implementation

### package.json core dependencies
react 18, react-dom 18, react-router-dom 6, axios, recharts 2,
zustand 4, react-syntax-highlighter, lucide-react, clsx,
tailwind-merge, tailwindcss 3, vite 5, typescript 5

### SmartChart.tsx — implement fully with Recharts
- BAR:   BarChart — horizontal if labels > 10 chars, vertical otherwise
- LINE:  LineChart — dot markers, smooth curves, date-formatted X axis
- PIE:   PieChart — CELL fills: ["#6366f1","#8b5cf6","#06b6d4","#10b981","#f59e0b","#ef4444","#ec4899","#84cc16"]
- STAT:  Large centered metric card with column name as label
- TABLE: Sortable table, alternating row colors, column type badges
         (blue=text, green=numeric, purple=date)

### ChatInterface.tsx — implement fully
- Full-height layout, input pinned to bottom, messages scroll upward
- Each result card contains:
  1. User's question — right-aligned pill
  2. Generated SQL — collapsible block with syntax highlighting
  3. BLOCKED queries — show reason only, no SQL
  4. SmartChart or error message
  5. AI explanation below chart
  6. Row count + execution time as subtle footer metadata
- Loading animation: cycle through these steps with a spinner:
  "Analyzing schema..." → "Generating SQL..." → "Running query..." → "Explaining results..."
- SQL edit mode: edit icon opens textarea, re-run button resubmits with sql_was_modified=true

### Sidebar.tsx
- List connections with colored status dots (green=tested OK, grey=untested)
- Active connection highlighted
- "Add Connection" button at bottom
- Collapses to icons on narrow screens


---

## docker-compose.yml

version: '3.8'
services:
  app-db:
    image: postgres:15-alpine
    environment:
      POSTGRES_DB: querymind
      POSTGRES_USER: querymind
      POSTGRES_PASSWORD: querymind_local
    ports:
      - "5433:5432"
    volumes:
      - app-db-data:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U querymind"]
      interval: 5s
      timeout: 5s
      retries: 5

  backend:
    build:
      context: ./backend
      dockerfile: Dockerfile
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://app-db:5432/querymind
      SPRING_DATASOURCE_USERNAME: querymind
      SPRING_DATASOURCE_PASSWORD: querymind_local
      CLAUDE_API_KEY: ${CLAUDE_API_KEY}
      JWT_SECRET: ${JWT_SECRET}
      ENCRYPTION_KEY: ${ENCRYPTION_KEY}
    depends_on:
      app-db:
        condition: service_healthy
    restart: on-failure

  frontend:
    build:
      context: ./frontend
      dockerfile: Dockerfile
    ports:
      - "3000:80"
    depends_on:
      - backend

volumes:
  app-db-data:

Also create:
- backend/Dockerfile: multi-stage (Maven build → slim JRE 21 runtime image)
- frontend/Dockerfile: node build → nginx static serve


---

## .env.example

# Anthropic Claude API
CLAUDE_API_KEY=sk-ant-...

# JWT signing secret (generate: openssl rand -hex 32)
JWT_SECRET=

# AES-256 key for encrypting stored DB passwords (generate: openssl rand -hex 32)
ENCRYPTION_KEY=


---

## README.md — write in full including:

1. Project headline — one sentence description
2. Demo screenshot placeholder: ![QueryMind Demo](docs/demo.png)
3. Architecture overview — text-based diagram:
   User → React Frontend → Spring Boot API → [Claude API | PostgreSQL App DB | User's PostgreSQL DB]
4. Key engineering decisions:
   - PostgreSQL-only (depth over breadth, pg_stats, information_schema richness)
   - Two-layer SQL safety (SqlValidationService + read-only HikariCP pool)
   - Schema context window strategy (relevance scoring for large schemas)
   - AES-256-GCM for credential encryption at rest
5. Local setup — step by step from git clone to docker-compose up
6. Environment variables — table with name, description, how to generate each
7. API reference — summary table of all endpoints
8. Roadmap — MySQL support, saved queries, CSV export, team sharing


---

## Build Order

Scaffold in this exact sequence:

1. Root files: docker-compose.yml, .env.example, .gitignore, README.md
2. Backend:
   a. pom.xml — complete with all dependencies
   b. application.yml and application-local.yml
   c. All Flyway SQL migrations
   d. All Kotlin entity/model classes and DTOs
   e. All Spring Data JPA repository interfaces
   f. SqlValidationService.kt — full implementation
   g. SchemaService.kt — full implementation
   h. ClaudeService.kt — full implementation with WebClient
   i. ConnectionService.kt — full implementation with HikariCP
   j. QueryExecutionService.kt and VisualizationService.kt
   k. All controllers — full request/response handling
   l. SecurityConfig.kt, JwtTokenProvider.kt, JwtAuthenticationFilter.kt
   m. GlobalExceptionHandler.kt
   n. backend/Dockerfile
3. Frontend:
   a. package.json, tsconfig.json, vite.config.ts, Tailwind config
   b. src/types/index.ts — all TypeScript types
   c. src/api/ — typed axios client layer
   d. Zustand stores
   e. All pages and components — full implementations
   f. frontend/Dockerfile
4. Tests:
   a. SqlValidationServiceTest.kt — full suite
   b. SchemaServiceTest.kt — with Testcontainers PostgreSQL
   c. QueryControllerTest.kt — integration tests

After scaffolding, run mvn clean compile inside /backend and fix any
compilation errors before finishing. Report what compiled successfully.
```

---

## After pasting into Claude Code — follow-up sequence

Run these prompts in order after the scaffold completes:

**Step 1:** `"Run mvn clean compile in /backend and fix any compilation errors"`

**Step 2:** `"Start docker-compose and confirm Flyway migrations run successfully"`

**Step 3:** `"Register a test user via POST /api/auth/register and confirm I get a JWT back"`

**Step 4:** `"Run npm install and npm run dev in /frontend and fix any TypeScript errors"`

**Step 5:** `"Connect to this Northwind PostgreSQL URL: [your URL] and run the query: show me total sales by product category sorted highest to lowest"`

---

## Demo database setup (Northwind)

The Northwind dataset is perfect for demos — real business data with orders,
customers, products, and employees. Load it into a local PostgreSQL instance
and connect QueryMind to it.

```bash
git clone https://github.com/pthom/northwind_psql.git
cd northwind_psql
psql -h localhost -p 5432 -U postgres -f northwind.sql
```

**Four demo queries that cover every chart type:**
- `"Show total sales by product category, highest to lowest"` → BAR chart
- `"What are the monthly revenue trends over time?"` → LINE chart
- `"What percentage of orders came from each country?"` → PIE chart
- `"How many total orders are in the database?"` → STAT card

These four in sequence make a compelling 90-second interview demo.

---

## Week-by-Week Build Plan

**Week 1 — Backend foundation**
Spring Boot running, migrations applied, auth working, connection management
with AES-256 encrypted passwords, ClaudeService generating SQL from a hardcoded
schema stub. Test via Postman.
Milestone: POST /api/queries returns a real Claude-generated SQL string.

**Week 2 — Full pipeline**
Real SchemaService using information_schema, SqlValidationService with full
test coverage, QueryExecutionService, VisualizationService, result explanation
step. Full end-to-end pipeline working.
Milestone: Paste NL question in Postman, get back SQL + results + chart type + explanation.

**Week 3 — Frontend**
Login page, connections manager, chat interface with SmartChart rendering all
four types, query history, loading states, SQL edit mode, polished UI.
Milestone: Full demo working entirely in browser.

**Week 4 — Deploy + portfolio polish**
Deploy to Railway (free tier). Record 90-second demo GIF with Northwind.
Write README with architecture decisions section.
Add live URL + GitHub to resume and LinkedIn.
Milestone: Send the link to a non-engineer and they can use it without help.
