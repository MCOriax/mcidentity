---
name: Async First Policy
description: The rule that no database or central server call ever blocks the main Bukkit or Folia thread, and how asynchronous work is composed.
tags:
  - agents/domain
  - area/threading
related:
  - "[[folia-threading-model]]"
  - "[[ram-caching-rules]]"
source-paths:
  - common/src/main/java/io/github/mcoriax/mcidentity/common/db/DatabaseExecutors.java
  - common/src/main/java/io/github/mcoriax/mcidentity/common/db/SqlAsyncRunner.java
updated: 2026-12-04
---

# Async First Policy

No database read or write may ever block the main Bukkit thread or a Folia region thread. ^async-rule

## Rules and Invariants

- Persistence runs on a background executor and returns `CompletableFuture`.
- Compose async work with `thenApply` / `thenCompose`; never call `.join()` or `.get()`
  on the game thread.
- Hop back to the `PlatformScheduler` only when the result must modify world state,
  entities or inventories, and only for that final step.

## Why

Blocking the main thread stalls the whole server, or a whole Folia region.
