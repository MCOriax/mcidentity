---
name: Folia Compatibility Check
description: A review checklist for auditing a new listener or scheduled task for Folia region-threading violations. Use before merging any listener or task that touches world, entity, inventory or storage state.
tags:
  - agents/skill
  - area/threading
related:
  - "[[folia-threading-model]]"
  - "[[async-first-policy]]"
updated: 2026-12-04
---

# Folia Compatibility Check

Outcome: a listener or task confirmed safe on Folia region threads, or a list of violations with fixes.

## When to Use

- A new or changed Bukkit listener or scheduler task.

## Steps

Answer each question YES or NO for the code under review; for every NO, record the
offending line and the fix.

1. Does it avoid Bukkit `getScheduler()` calls and use `PlatformScheduler` instead?
2. Are all world and block mutations run on the region that owns the location?
3. Are all entity, player and inventory mutations run on that entity's scheduler?
4. Does it avoid touching entities or blocks outside the region it currently owns?
5. Are all database reads and writes async, hopping back through `PlatformScheduler`
   only for the world-state step?
6. Does it avoid unsynchronized static mutable shared state?

## Verification

- Every answer is YES, and `./gradlew build` passes.
