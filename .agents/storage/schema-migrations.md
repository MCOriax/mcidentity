---
name: Schema Migrations
description: How MCIdentity creates its tables and collections on boot through initializeSchema, and the rules for keeping that idempotent and in sync across backends.
tags:
  - agents/domain
  - area/storage
related:
  - "[[storage-abstraction]]"
  - "[[sql-injection-prevention]]"
source-paths:
  - common/src/main/java/io/github/mcoriax/mcidentity/common/db/
updated: 2026-12-04
---

# Schema Migrations

Tables and MongoDB collections are created on boot by `initializeSchema`; there is no separate migration runner.

## Key Concepts

- `IMCIdentityDB.initializeSchema` runs on every boot (called from
  `MCIdentityProvider`) and must be idempotent.
- The SQL tables are `identity_professions`, `player_stats`, `player_professions`,
  `player_profession_progress` and `profession_logs`, created with
  `CREATE TABLE IF NOT EXISTS` in each dialect class (`SQLiteDB`, `MySQLDB`, `PostgreSQLDB`).

## Rules and Invariants

- Guard every `CREATE TABLE` and `CREATE INDEX` with an existence check where the
  dialect supports it (`IF NOT EXISTS`).
- Never drop or recreate existing tables during initialization; that loses player data.
- Prefer additive changes (a new nullable column, a new collection).
- Keep any schema change synchronized across SQLite, MySQL, PostgreSQL and MongoDB,
  and update `wiki/reference/database.md` in the same change.

^schema-rules
