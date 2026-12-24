---
name: EXP Write Order
description: The saves of one player run in order, and the SQL backends keep their connections open.
tags:
  - agents/history
date: 2026-12-25
---

# EXP Write Order

## Order per Player

- MySQL and PostgreSQL run four writes at once, so an older EXP value could be stored after a newer one. With PostgreSQL the last stored value was wrong in 6 of 20 bursts of 100 writes.
- `OrderedPlayerDB` wraps every backend and starts a call for a player only after the one before it, through `PlayerQueue`. An EXP write that still waits is skipped when a newer one arrives. The same test then gave 0 wrong values of 20.

## Kept Connections

- `AbstractSqlDB` opened a connection for every call. It now holds a HikariCP pool with as many connections as worker threads.
- Time per EXP write in the same bursts: SQLite 1.62 ms before and 0.17 ms after, PostgreSQL 1.86 ms before and 0.03 ms after, both changes together.
- Not run: MySQL, MongoDB and a live server.
