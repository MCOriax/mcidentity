---
name: Create Database Backend
description: Steps for implementing a new storage backend behind the IMCIdentityDB contract and registering it in the backend factory.
---

# Create Database Backend

## Steps

1. **Implement the contract.** Create the backend under `common/db`, or
   `common/central` for a remote service, and implement every method of
   `api/db/IMCIdentityDB`. For a SQL dialect, extend `AbstractSqlDB` to reuse
   the shared JDBC logic.
2. **Register it.** Handle the new `database.type` value in
   `MCIdentityManager.createDatabase`.
3. **Async only.** See [Async-First Policy](../../performance/async-first-policy.md).
4. **Validate inputs.** See
   [SQL Injection Prevention](../../database/sql-injection-prevention.md).
5. **Schema.** See [Schema Migrations](../../database/schema-migrations.md).
6. **Safe degradation.** See [Safe Degradation](../../ethics/safe-degradation.md).
7. **Test.** Add coverage under `common/src/test/java` mirroring the existing
   backends (a real SQLite file, mocked drivers for MySQL, PostgreSQL and
   MongoDB), and extend `DatabaseFactoryTest`.
8. **Docs.** Update `wiki/reference/database.md` and `wiki/environments/env.md`.
