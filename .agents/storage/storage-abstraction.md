---
name: Storage Abstraction
description: The rule that IMCIdentityDB is the single persistence facade, where the backend is chosen, and how the provider layers the session cache on top.
tags:
  - agents/domain
  - area/storage
related:
  - "[Create Database Backend](../skills/create-database-backend/SKILL.md)"
  - "[[ram-caching-rules]]"
source-paths:
  - api/src/main/java/io/github/mcoriax/mcidentity/api/db/
  - common/src/main/java/io/github/mcoriax/mcidentity/common/DatabaseFactory.java
  - common/src/main/java/io/github/mcoriax/mcidentity/common/db/
updated: 2026-12-25
---

# Storage Abstraction

`IMCIdentityDB` is the single persistence facade; game code never knows the storage type.

## Structure

| Path | Role |
|---|---|
| `api/.../api/db/IMCIdentityDB.java` | The persistence contract. |
| `common/.../common/DatabaseFactory.java` | Maps a `database.type` value to a backend. |
| `common/.../common/OrderedPlayerDB.java` | Wraps the backend: the calls of one player run in order. See [[ram-caching-rules]]. |
| `common/.../common/db/` | `SQLiteDB`, `MySQLDB`, `PostgreSQLDB`, `MongoDB`, the shared `AbstractSqlDB` and its single-purpose helpers, and `DatabaseWorker`, the thread pool with the failure rules every backend shares. |
| `common/.../common/central/` | `MCIdentityCentralServer`, the backend for the central REST server. See [[central-server-rest-specs]]. |

## Rules and Invariants

- Game code must never depend on a concrete backend: SQLite, MySQL, PostgreSQL,
  MongoDB or the central server. ^facade-rule
- Backend selection happens once, in `DatabaseFactory.create`, driven by the
  `database.type` config value (`sqlite`, `mysql`/`mariadb`, `postgresql`/`postgres`,
  `mongodb`/`mongo`, `central`/`central_server`).
- Share SQL logic through `AbstractSqlDB` and its helpers; keep dialect specifics inside
  the concrete backend.
- `AbstractSqlDB` holds the HikariCP pool, as many connections as worker threads. HikariCP
  comes from MCLibs at runtime and is `compileOnly`. The pool does not fail at start-up, so
  `StorageRetry` can wait for a storage that is down.
- `PlayerCharacters` layers the RAM session cache on top of the facade, behind
  `MCIdentityProvider`. Callers use
  the provider, not a concrete backend.
- Several servers share one storage. `replaceProgress` writes only when the stored row is
  still the expected one, and `changeStats` adds to several stats in one statement that
  refuses a value below 0. Every backend does both in the storage itself.
- `mysql.ssl` and `postgresql.ssl` choose between "encrypt when offered" and "check the
  certificate" through the URL helpers of MCLibs, which also set the timeouts.
- New backends implement the full contract; follow [Create Database Backend](../skills/create-database-backend/SKILL.md). Do not
  add backend-specific methods to game-facing code.
- `DatabaseWorker` and `CentralStorageClient` are public because the add-ons build their
  own backends on them. Treat a change to either as a change to a published contract.
