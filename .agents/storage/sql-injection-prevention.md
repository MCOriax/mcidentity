---
name: SQL Injection Prevention
description: Rules for binding values with PreparedStatement and validating dynamic stat column and field names against the StatKeys allow-list in every backend.
tags:
  - agents/domain
  - area/storage
related:
  - "[[storage-abstraction]]"
source-paths:
  - common/src/main/java/io/github/mcoriax/mcidentity/common/db/StatKeys.java
  - common/src/main/java/io/github/mcoriax/mcidentity/common/db/StatStatements.java
  - common/src/main/java/io/github/mcoriax/mcidentity/common/db/AbstractSqlDB.java
updated: 2026-12-25
---

# SQL Injection Prevention

Every SQL value is bound, and every dynamic column or field name is checked against `StatKeys`.

## Rules and Invariants

- Use `PreparedStatement` for all JDBC calls. Never concatenate player input into SQL
  text; bind every value as a parameter. ^bind-values-rule
- Column names cannot be bound. A dynamic column name (stats) must pass
  `StatKeys.isValid` before it is placed into a query. Reject anything not in the
  allow-list; never sanitize by escaping. ^stat-keys-rule
- `StatKeys.requireChangeable` is the check for `changeStats`, which also allows `stat_points`.
- Keep SQL statements constant. Shared statement building lives in `AbstractSqlDB`,
  `StatStatements` and the other `common/db` helpers so a single backend cannot bypass
  the check.
- MongoDB and the central server client validate dynamic stat keys with the same
  `StatKeys.isValid` check (`MongoDB`, `MCIdentityCentralServer`).
