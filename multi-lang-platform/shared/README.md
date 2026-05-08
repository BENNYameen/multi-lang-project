# Shared cross-service notes

This folder holds **lightweight protocol hints** duplicated imperfectly in each service (intentionally messy).

## Correlation identifier

- **HTTP header:** `X-Correlation-ID` (see `correlation.json`).
- Java sets it in `CorrelationIdFilter` and forwards it over RestTemplate to the gateway.
- Node reads/creates it in `correlationMiddleware` and forwards to Java on proxy calls.

## Kafka topics

| Topic | Typical producers | Typical consumers |
|-------|-------------------|-------------------|
| `orders.created` | java-core | external analytics (not included) |
| `inventory.adjust` | ops scripts / node admin (not included) | java-core |
| `payment.commands` | java-core | java-core settlement listener |
| `payment.commands.dlq` | java-core on failure | **none wired** (debt) |

## Redis key prefixes (informal)

- `inv:sku:{sku}` — Java inventory qty snapshot (JSON map shape `{quantity: n}`)
- `notify:queue` — Node gateway list queue (JSON strings)
- `otp:{phone}` — Node OTP string TTL
