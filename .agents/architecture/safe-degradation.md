---
name: Safe Degradation
description: Failure-handling rules that keep storage and central server errors from corrupting player state or crashing the game thread, including cold-boot login protection.
tags:
  - agents/domain
  - area/architecture
related:
  - "[[ram-caching-rules]]"
  - "[[central-server-rest-specs]]"
source-paths:
  - common/
  - bukkit/src/main/java/io/github/mcoriax/mcidentity/bukkit/listeners/PlayerLoginListener.java
updated: 2026-12-25
---

# Safe Degradation

Storage and central server failures must never corrupt player state or reach the game thread.

## Rules and Invariants

- **A failure is not "no data".** Every `IMCIdentityDB` call that fails is logged and
  completes its future with the error (`DatabaseWorker.write` and `readOrThrow`,
  `CentralStorageClient.write` and `readOrThrow`). An empty `Optional` only means that nothing
  is stored. The fallback `read` of both classes is for values nobody writes back.
- **Callers handle the error.** Commands, menus and `OnPlayerJoin` tell the player. A player
  whose data did not load has no session, and everything that needs one is refused.
- **Never corrupt on write failure.** If a write cannot be confirmed, keep the last
  known-good in-memory state; do not overwrite RAM with partial results.
- **Cold-boot login protection.** When the central server or backend is not reachable,
  `PlayerLoginListener` refuses the connection with a clear message rather than
  admitting the player with empty state that could be persisted over their real data.
- **Fail closed.** Prefer refusing an action to performing a destructive or ambiguous
  one. Log enough context to diagnose without logging secrets (see [[secret-management]]).
- **Storage start-up repeats.** `StorageRetry` tries every ten seconds until the schema
  exists and the professions are registered. An unknown `database.type` or an invalid
  connection setting disables the plugin instead.
- **Closing waits for the queue.** `OrderedPlayerDB.shutdown()` waits up to ten seconds for the
  waiting calls of every player. Then `DatabaseWorker.shutdown()` waits up to ten seconds for
  the writes already queued, before the driver closes.

^degradation-rules
