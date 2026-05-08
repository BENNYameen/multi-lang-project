# Architecture overview

## Runtime topology

Public traffic typically hits **Nginx**, which forwards `/api/v1/` to the **Node gateway**. The gateway authenticates many routes, proxies to **Java Core**, records **audit documents** in **MongoDB**, fans out **WebSocket** events, and uses **Redis** for OTP TTLs and a simple notification queue list.

**Java Core** owns authoritative relational state in **PostgreSQL** (users, inventory, orders, payments, read-model projections), caches inventory snapshots in **Redis** (with deliberate invalidation gaps), and streams domain events on **Kafka** (orders, inventory adjustments, payment commands, payment DLQ).

## Technology choices

| Concern | Implementation |
|---------|------------------|
| HTTP API (core) | Spring Web, SpringDoc OpenAPI |
| Security | JWT (HS256), role names embedded in claims |
| Persistence | PostgreSQL + Flyway |
| Read models | `order_read_summary` table (partial CQRS) |
| Async | Spring Kafka producers/consumers |
| Cache | Spring Data Redis (`String` → `Map` qty cache) |
| Gateway | Express + Socket.IO + mongoose |
| Edge | Nginx reverse proxy |

## Service communication

- **Sync REST:** Node → Java (`JAVA_CORE_URL`), Java → Node internal notify (`GATEWAY_BASE_URL`).
- **Async:** Kafka topics `orders.created`, `inventory.adjust`, `payment.commands`, `payment.commands.dlq`.
- **Shared Redis:** inventory cache keys (`inv:sku:*`), gateway notification queue (`notify:queue`), OTP keys (`otp:*`).

## Observability

Spring Boot Actuator exposes `health`, `metrics`, `prometheus` (see `infra/prometheus-scrape.example.yml`). Gateway logs slow requests from `auditMiddleware`.

## Diagram

Source: [`diagrams/service-communication.mmd`](diagrams/service-communication.mmd) — open in GitHub or any Mermaid viewer.
