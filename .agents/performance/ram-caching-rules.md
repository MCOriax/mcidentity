---
name: RAM Caching Rules
description: RAM-first update order, async writes, and passive EXP flush rules for in-memory state.
---

# RAM Caching Rules

Rules for the in-memory session state behind `MCIdentityManager`.

## Update Order

1. **RAM first.** Update the online player's `ActiveProfessionSession` (held by
   `SessionCache`) for
   instant player feedback.
2. **Async write.** Persist the change to the database asynchronously; do not
   block the game thread.
3. **Reconcile on failure.** If the write fails, keep the last known-good RAM
   state and degrade safely — never overwrite RAM with a partial result.

## Passive EXP

* Passive base-profession EXP accrues in memory, keyed by player UUID, and
  `bukkit/util/PassiveExpService` flushes it in bulk on a fixed async interval,
  not per tick.
* `PassiveExpService` flushes everything still buffered on shutdown.

## Cache Discipline

* Reads prefer the cache; cold reads query the backend async and populate the
  cache.
