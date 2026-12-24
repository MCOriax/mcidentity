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

- **Read failures resolve to neutral fallbacks.** A failed database read returns an
  empty `Optional`, a zero value or a documented default, never an exception that
  reaches the main Bukkit or Folia thread.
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
