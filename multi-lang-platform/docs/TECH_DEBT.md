# Technical debt ledger (sample)

Use this file as a checklist for refactors, code review practice, and static analysis rule tuning.

| Area | Smell | Notes |
|------|-------|-------|
| Security | Swallowed JWT parse errors | Harden filter; consistent 401 |
| Redis | Missing invalidation | Align all write paths; consider evented eviction |
| Kafka | DLQ topic without consumer | Add replay tool + idempotency keys |
| CQRS | Partial projection sync | Event-driven projector vs synchronous upsert |
| Node | Duplicate JWT helpers | Merge `requireJwt` variants |
| Node | `forceExit` in Jest | Fix worker interval teardown |
| Money | Duplicated rules Java/TS | Shared library or contract tests |
| DB | Missing composite index | `order_read_summary` query path |
| Ops | Hard-coded secrets in compose | Replace with secret manager references |
| API | Weak authorization on summaries | Bind email parameter to token subject |
| Logging | `System.out` in Java main | Replace with structured logging |

Search the codebase for `TODO`, `FIXME`, and `BUG` comments for additional hotspots.
