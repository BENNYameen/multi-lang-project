# Setup and configuration

## Ports (default Compose)

| Service | Port |
|---------|------|
| Nginx | 80 |
| Java Core | 8080 |
| Node gateway | 4000 |
| PostgreSQL | 5432 |
| MongoDB | 27017 |
| Redis | 6379 |
| Kafka (host) | 9092 |
| Zookeeper | 2181 |

## Environment variables

### Java (`java-core-engine`)

| Variable | Purpose |
|----------|---------|
| `SPRING_PROFILES_ACTIVE` | Use `docker` in Compose |
| `SPRING_DATASOURCE_*` | PostgreSQL |
| `SPRING_DATA_REDIS_*` | Redis |
| `SPRING_KAFKA_BOOTSTRAP_SERVERS` | `kafka:29092` in Compose |
| `JAVA_CORE_JWT_SECRET` | HS256 secret (≥32 bytes) |
| `GATEWAY_BASE_URL` | Internal notify target |

### Node (`node-gateway`)

| Variable | Purpose |
|----------|---------|
| `PORT` | Listen port (4000) |
| `MONGODB_URI` | Audit DB |
| `REDIS_URL` | Queue + OTP |
| `JAVA_CORE_URL` | Upstream Java |
| `JWT_SECRET` | Must match Java secret |

## Health probes

- Gateway: `GET http://localhost:4000/health`
- Java: `GET http://localhost:8080/actuator/health`
- Nginx: `GET http://localhost/health` (proxies to gateway)

## First requests

```bash
BASE=http://localhost/api/v1   # via Nginx
curl -s "$BASE/auth/login" -H 'Content-Type: application/json' \
  -d '{"email":"buyer@example.com","password":"password"}'
```

Use returned `accessToken` for authenticated calls.

## Kafka readiness

On constrained laptops, Kafka may take **minutes** after first `docker compose up`. Java begins after `depends_on: kafka: service_started` — consumers may log connection retries until the broker accepts clients.

## MongoDB migrations

Gateway uses Mongoose without versioned migrations on purpose (debt). Collections are created implicitly (`audit_entries`).
