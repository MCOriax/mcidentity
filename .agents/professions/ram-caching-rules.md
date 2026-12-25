---
name: RAM Caching Rules
description: How the online player's session, the EXP ledger and storage work together, where health is kept, and the passive EXP bulk flush.
tags:
  - agents/domain
  - area/professions
related:
  - "[[identity-data-model]]"
  - "[[async-first-policy]]"
source-paths:
  - common/src/main/java/io/github/mcoriax/mcidentity/common/SessionCache.java
  - common/src/main/java/io/github/mcoriax/mcidentity/common/PlayerCharacters.java
  - common/src/main/java/io/github/mcoriax/mcidentity/common/ExpLedger.java
  - bukkit/src/main/java/io/github/mcoriax/mcidentity/bukkit/util/PassiveExpService.java
updated: 2026-12-25
---

# RAM Caching Rules

Storage decides what a player has. The session in RAM shows it, with earned EXP on top.

## Update Order

1. **EXP.** `ExpLedger` shows earned EXP in the session at once and adds it to the
   *stored* progress: read, count the levels, `replaceProgress` with what was read as the
   expected value, and read again when another server was first. A level pays its stat
   points only after storage accepted it. EXP and points that were not stored stay in the
   ledger; `retryExp` tries them again.
2. **Stats, profession and set values.** `PlayerCharacters` puts them into the session after
   storage accepted them. Stats change by an amount (`changeStats`), all or nothing. A write
   of a total (`updateStats`, `updateProgress`) is only for a value somebody decided.
3. **Order per player.** `OrderedPlayerDB` starts a call for a player only after the call
   before it ended, because the MySQL and PostgreSQL backends run four calls at once.
   `inOneTurn` runs several calls as one.
4. **Failure.** A failed call changes nothing in RAM; see [[safe-degradation]].

## Health, Food and Energy

- The session holds the only health. `StatsListener` takes the final damage (after armor and
  absorption) from it, and the vanilla bar gets damage only when nothing is left. Healing goes
  into the session too, scaled from the bar. `IdentityVisuals` draws the bar.
- `LiveValues` keeps the three values in the player's Persistent Data Container on quit and
  on plugin stop, so leaving does not heal. They are not shared between servers.

## Combat Order

The strength bonus is added at `NORMAL`, dodges and shields resolve at `HIGH`, the
player's session takes the damage at `HIGHEST`, where `StatsListener` also pays the EXP for
damage taken, and the attacker's EXP is awarded at `MONITOR`. A
`MONITOR` handler never changes the event.

## Passive EXP

- Passive base-profession EXP accrues in memory keyed by player UUID.
  `bukkit/util/PassiveExpService` flushes it in bulk on a fixed async interval
  (`FLUSH_PERIOD_MILLIS`), not per tick, and calls `retryExp` with it.
- A player's buffer is also flushed when they quit, before their session leaves RAM.
- On shutdown `PassiveExpService` flushes everything still buffered and waits up to
  10 seconds, logging a warning if the flush does not finish.

## Cache Discipline

- Reads prefer the cache; cold reads query the backend asynchronously and populate
  the cache.
