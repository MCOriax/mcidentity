---
name: Security Audit
description: Failed reads no longer reset players, two servers share one storage safely, health is one pool, and the endless EXP farms are closed.
tags:
  - agents/history
date: 2026-12-25
---

# Security Audit

## Storage

- A failed read answered "no data", so the next save wrote level 1 over a real player. Failed calls now complete with their error. This also changes `DatabaseWorker.write` and `CentralStorageClient.write`, which the add-ons use.
- `ExpLedger` adds EXP to the stored progress with a compare-and-set, keeps what could not be stored, and pays stat points only for a stored level.
- Stats change by an amount in one statement (`changeStats`). The central backend needs the routes `stats/change` and `expected` of the central server.
- MySQL and PostgreSQL use the MCLibs addresses with timeouts, and the new key `ssl`. MCLibs 0.7.0 signs the requests to the central server.

## Health

- The session holds the only health. The drop to 0.2 health, the double armor and the endless absorption hearts are gone, and potions heal.
- `LiveValues` keeps health, food and energy over a reconnect.

## EXP

- `BlockMark` replaces `BlockFlag`: rewarded places and placed ores and logs live in the chunk, at most 4096 of a kind.
- `ResultClick`, `FairFight` and `ReversibleCrafts` stop EXP for clicks that move nothing, for players, pets and spawner mobs, and for crafts that go back and forth.

## Not run

- MySQL, PostgreSQL, MongoDB, the central server and a live Minecraft server. The unit tests cover SQLite and the logic.
