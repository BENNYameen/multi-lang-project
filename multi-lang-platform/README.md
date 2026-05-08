# Multi-language enterprise practice platform

Training-oriented monorepo that simulates a **multi-year**, **multi-team** backend: a Spring Boot core, a Node.js gateway, Dockerized infra, intentional rough edges, and documentation for exercises (static analysis, refactors, integration tests, DevOps).

## Repository layout

| Path | Purpose |
|------|---------|
| `services/java-core-engine/` | Java 21, Spring Boot: users, catalog/inventory, orders, payments, Kafka, Redis, Flyway |
| `services/node-gateway/` | Node 20 + Express + TypeScript: API gateway, websockets, MongoDB audit, Redis queue helpers |
| `docker/` | `docker-compose.yml`, Dockerfiles, `nginx.conf` |
| `shared/` | Lightweight protocol notes (correlation ID, topics) |
| `infra/` | Example monitoring / scrape configs |
| `scripts/` | Local helper scripts |
| `docs/` | Architecture, debt ledger, Postman collection |
| `.github/workflows/` | Example CI |

## Quick start (Docker Compose)

From `docker/`:

```bash
cd docker
docker compose up --build
```

- **Through Nginx:** `http://localhost` → `/api/v1/*` → Node gateway → Java (and direct Java Swagger under `/swagger-ui`).
- **Direct:** Java `http://localhost:8080`, Node `http://localhost:4000`.

### Seed users (PostgreSQL)

| Email | Password | Role |
|--------|----------|------|
| `admin@example.com` | `password` | ADMIN |
| `buyer@example.com` | `password` | BUYER |

JWT signing uses a long shared secret (see compose env). **Do not reuse in real deployments.**

## Local development (without full stack)

### Java service

Requires **JDK 21** and Maven 3.9+.

```bash
cd services/java-core-engine
# Start Postgres + Redis + Kafka locally or use Testcontainers-style workflows in your own setup.
mvn spring-boot:run
```

Profile **`docker`** is activated in Compose (`SPRING_PROFILES_ACTIVE=docker`).

### Node gateway

```bash
cd services/node-gateway
pnpm install --frozen-lockfile
cp .env.example .env   # optional; defaults match typical local ports
pnpm run dev           # tsx src/server.ts
pnpm run build
pnpm run test
pnpm run test:coverage   # vitest + v8 coverage -> coverage/
pnpm exec biome check .
pnpm run stryker
node scripts/ts_all_defs_uses.mjs
```

See [`docs/STATIC_ANALYSIS.md`](docs/STATIC_ANALYSIS.md) for SpotBugs / PMD / CPD paths and CI hints.

## Tests

```bash
# Java (JDK 21)
cd services/java-core-engine && mvn test
# CI parity (tests + SpotBugs + PMD/CPD):
# mvn verify

# Node (pnpm + Vitest)
cd services/node-gateway && pnpm install && pnpm run test
```

Vitest replaced Jest for coverage / Stryker compatibility. See [`docs/STATIC_ANALYSIS.md`](docs/STATIC_ANALYSIS.md) for analyzer outputs and `pnpm` commands.

## API flow (happy path)

1. `POST /api/v1/auth/login` on the gateway (proxied to Java) → JWT.
2. `POST /api/v1/orders` with `Authorization: Bearer …` → Java creates order, reserves stock, writes payment pending, publishes Kafka `orders.created`, calls gateway internal notify, enqueues `payment.commands`.
3. `PaymentCommandsListener` settles payment (with simulated failures and DLQ publishes).
4. Gateway pushes a Redis-backed notification queue and emits Socket.IO `order-event`.

## Documentation

- [`docs/STATIC_ANALYSIS.md`](docs/STATIC_ANALYSIS.md) — SpotBugs / PMD / CPD / Biome / pnpm CI paths
- [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) — components and data stores
- [`docs/SETUP.md`](docs/SETUP.md) — ports, env vars, troubleshooting
- [`docs/TECH_DEBT.md`](docs/TECH_DEBT.md) — intentional issues for exercises
- [`docs/KNOWN_ISSUES.md`](docs/KNOWN_ISSUES.md) — production-like footguns
- [`docs/diagrams/service-communication.mmd`](docs/diagrams/service-communication.mmd) — Mermaid diagram source
- [`docs/postman_collection.json`](docs/postman_collection.json) — starter requests

## CI example

See `.github/workflows/ci.yml` (Java tests in a JDK 21 container, Node lint/build/test).

## License

MIT — sample / educational use.
