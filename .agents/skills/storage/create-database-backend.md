---
name: Create Database Backend
description: Steps for implementing a new storage backend behind the IMCIdentityDB contract and registering it in DatabaseFactory. Use when MCIdentity must persist to a new database or remote service.
tags:
  - agents/skill
  - area/storage
related:
  - "[[storage-abstraction]]"
  - "[[sql-injection-prevention]]"
  - "[[schema-migrations]]"
updated: 2026-12-04
---

# Create Database Backend

Outcome: a new `database.type` value backed by a full `IMCIdentityDB` implementation.

## When to Use

- Adding a database dialect or remote storage service.

## Steps

1. **Implement the contract.** Create the backend under `common/db`, or `common/central`
   for a remote service, and implement every method of `api/db/IMCIdentityDB`. For a
   SQL dialect, extend `AbstractSqlDB` to reuse the shared JDBC logic.
2. **Register it.** Handle the new `database.type` value in `DatabaseFactory.create`.
3. **Async only.** Follow [[async-first-policy]].
4. **Validate inputs.** Follow [[sql-injection-prevention]].
5. **Schema.** Follow [[schema-migrations]].
6. **Failure handling.** Follow [[safe-degradation]].
7. **Test.** Add coverage under `common/src/test/java` mirroring the existing backends
   (a real SQLite file, mocked drivers for MySQL, PostgreSQL and MongoDB), and extend
   `DatabaseFactoryTest`.
8. **Docs.** Update `wiki/reference/database.md` and `wiki/environments/env.md`.

## Verification

```bash
./gradlew :common:test
```
