# Known issues (realistic sharp edges)

1. **Kafka readiness:** Services may start before Kafka is fully online; expect transient connection errors.
2. **Cache poisoning:** `InventoryService.decrementStock` does not evict Redis keys — stale reads until TTL expires.
3. **JWT error handling:** Invalid bearer tokens are swallowed in `JwtAuthenticationFilter` (may yield confusing 401/403 patterns).
4. **Payment simulation:** Some order IDs fail settlement on purpose; messages land on `payment.commands.dlq` without a consumer wired.
5. **Read model drift:** `order_read_summary` can diverge from truth during failures or partial transactions.
6. **Gateway audit failures:** Audit inserts are fire-and-forget; failures only hit stdout.
7. **Nginx vs direct access:** Mixing direct Java access and gateway access can confuse correlation IDs if clients skip the gateway.
8. **Jest worker warning:** Timer / open-handle warning unless `forceExit` is set (see Jest config).

These are **intentional** for training scenarios (incident drills, observability exercises, refactors).
