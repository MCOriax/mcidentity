---
name: create-database-backend
description: Steps for implementing a new storage backend behind the IMCIdentityDB contract and registering it in DatabaseFactory. Use when MCIdentity must persist to a new database or remote service.
metadata:
  tags: agents/skill area/storage
  related: "storage-abstraction sql-injection-prevention schema-migrations"
  updated: "2026-12-24"
---

# Create a Database Backend

Outcome: a new `database.type` value with a full `IMCIdentityDB` implementation.

## When to Use

- MCIdentity must store its data in another database or remote service.

## Prerequisites

- The contract is `api/src/main/java/io/github/mcoriax/mcidentity/api/db/IMCIdentityDB.java`. The backends are in `common/src/main/java/io/github/mcoriax/mcidentity/common/`: `db/` for databases, `central/` for a remote service.
- No Bukkit type in `common`.

## Steps

1. Create the class. A SQL database extends `AbstractSqlDB`, which holds the shared JDBC work; look at `MySQLDB`. Another store implements every method of `IMCIdentityDB`; look at `MongoDB`.
2. Run every call on the `DatabaseWorker` and return its `CompletableFuture`. Never block the caller.
3. Bind every value with a `PreparedStatement`. A column or field name that comes from a stat cannot be bound: check it with `StatKeys` first.
4. Create tables in `initializeSchema`. It runs at every start, so each table and index is created only when it is missing. Never drop or rebuild a table, and keep the same tables and columns as the other backends.
5. Let a failure complete the future with the exception. The classes above the backend log it and answer with an empty result.
6. Handle the new `database.type` in `DatabaseFactory.create`. Read its settings in `bukkit/.../bukkit/config/DatabaseOptions.java` and add them to `platforms/engine/src/main/resources/config.yml`.
7. A driver that MCLibs does not list yet goes into the `plugin.yml` of MCLibs (`MCEngine/plugin-libs`) first, and MCLibs is released. Then declare it `compileOnly` in `common/build.gradle`, at the version MCLibs lists. Never add a `libraries` block here and never shade a driver.
8. Test it in `common/src/test/java/io/github/mcoriax/mcidentity/common/db/`: a real file for an embedded database, a mocked driver for the rest. Extend `DatabaseFactoryTest`.
9. Update `wiki/reference/database.md` and `wiki/environments/env.md`. Passwords in examples are placeholders.

## Verification

```bash
./gradlew :common:test
./gradlew build
```
