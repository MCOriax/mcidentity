---
name: 2026-12-24 Provider API
description: Task record for moving the whole API into MCIdentityProvider and letting other plugins add professions, effects and EXP actions; planned for 7.0.0.
tags:
  - agents/history
  - area/architecture
date: 2026-12-24
---

# Provider API

**Status:** done on `refactor/provider-api`, not released

## Goal

One file holds the API, and another plugin can add to the profession system from its own jar: [[0007-one-api-file]].

## Changes

- `MCIdentityProvider` only delegates. New classes hold its work: `PlayerCharacters`, `ProfessionEffects`, `ProfessionStorage`. `SessionCache`, `PlayerStateStore` and `ProfessionRegistry` are instances now, and `MCIdentityManager` and `IdentityProvider` are gone.
- New functions: `registerProfession`, `registerProfessions`, `getProfession`, `hasProfession`, `getProfessions`, `awardExp` (three forms), `registerEffect`.
- A profession file takes a new key, `effects`. A file with broken YAML or a value that cannot work is skipped with a warning; before, it was registered with default values.
- Files load by name order, and the first of two files with the same code wins.
- Target keys such as `ZOMBIE` match in any letter case, and overlapping amount ranges are tried in file order.
- `addStat` updates the session of an online player. Before, the next stat write undid it.
- Progress and stats go to RAM first and are not written to RAM again when storage answers, so a slow write cannot bring an older value back.
- The wiki said that `stats` and `stats_random` of a profession are given to a player. No code ever did that; the page says so now.

## Verification

- `./gradlew build` passes. Not run on a live server.
