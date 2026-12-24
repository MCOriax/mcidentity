---
name: RAM Caching Rules
description: The RAM-first update order for the online player's session, asynchronous writes, failure reconciliation, and the passive EXP bulk flush.
tags:
  - agents/domain
  - area/professions
related:
  - "[[identity-data-model]]"
  - "[[async-first-policy]]"
source-paths:
  - common/src/main/java/io/github/mcoriax/mcidentity/common/SessionCache.java
  - common/src/main/java/io/github/mcoriax/mcidentity/common/PlayerCharacters.java
  - bukkit/src/main/java/io/github/mcoriax/mcidentity/bukkit/util/PassiveExpService.java
updated: 2026-12-25
---

# RAM Caching Rules

In-memory session state is updated first and persisted asynchronously.

## Update Order

1. **RAM first.** `PlayerCharacters` updates the online player's `ActiveProfessionSession`
   (held by `SessionCache`) before it writes progress or stats, for instant feedback. It does
   not update again when the write ends, so a slow write never puts an older value back.
   `setActiveProfession` and `addStat` update RAM after the write, because they need what
   storage answers.
2. **Async write.** Persist the change asynchronously; see [[async-first-policy]].
3. **Order per player.** `OrderedPlayerDB` starts a call for a player only after the call
   before it ended, because the MySQL and PostgreSQL backends run four calls at once. An EXP
   write that still waits is skipped when a newer one for the same profession arrives.
4. **Reconcile on failure.** If the write fails, keep the last known-good RAM state;
   see [[safe-degradation]].

## Combat Order

The strength bonus is added at `NORMAL`, dodges and shields resolve at `HIGH`, the
player's session absorbs the damage at `HIGHEST`, and EXP is awarded at `MONITOR`. A
`MONITOR` handler never changes the event.

## Passive EXP

- Passive base-profession EXP accrues in memory keyed by player UUID.
  `bukkit/util/PassiveExpService` flushes it in bulk on a fixed async interval
  (`FLUSH_PERIOD_MILLIS`), not per tick.
- A player's buffer is also flushed when they quit, before their session leaves RAM.
- On shutdown `PassiveExpService` flushes everything still buffered and waits up to
  10 seconds, logging a warning if the flush does not finish.

## Cache Discipline

- Reads prefer the cache; cold reads query the backend asynchronously and populate
  the cache.
