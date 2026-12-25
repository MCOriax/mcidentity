---
name: Identity Data Model
description: The MCIdentity character model since 5.0.0, covering one character per player keyed by the player UUID, the worn profession, per-profession progress, stats, wearing, and the RAM session.
tags:
  - agents/domain
  - area/professions
related:
  - "[[ram-caching-rules]]"
  - "[[0004-key-characters-by-player-uuid]]"
source-paths:
  - api/src/main/java/io/github/mcoriax/mcidentity/api/model/
  - common/src/main/java/io/github/mcoriax/mcidentity/common/BaseProfession.java
  - common/src/main/java/io/github/mcoriax/mcidentity/common/SessionCache.java
  - common/src/main/java/io/github/mcoriax/mcidentity/common/ProfessionEffects.java
  - bukkit/src/main/java/io/github/mcoriax/mcidentity/bukkit/profession/ProfessionWearing.java
updated: 2026-12-25
---

# Identity Data Model

Since 5.0.0 MCIdentity is a profession manager: one character per player, keyed by the player UUID. There are no identity UUIDs, identity items, aliases or alternative identities, and nothing is migrated from 4.x.

## Key Concepts

- `player_stats` holds the unspent stat points and the nine stats (`energy`, `health`,
  `food`, `strength`, `defense`, `wisdom`, `luck`, `agility`, `resilience`). Stats
  belong to the player, not to a profession.
- `player_professions` holds the worn profession. No row means the base `player`
  profession (`BaseProfession`, hardcoded, never configurable through YAML).
- `player_profession_progress` holds level and EXP per (player, profession). A
  profession never worn starts at level 1 (`ProfessionProgressRecord.starting()` in
  `common/model`).
- `/identity stats add` spends points with one `changeStats` call through `commands/utils/UpdateIdentityStats`, which
  fires the cancellable `MCIdentityStatAddEvent` first. `common` is pure Java, so
  `MCIdentityProvider.addStat` cannot fire it.
- Every level of any profession grants `BaseProfession.STAT_POINTS_PER_LEVEL` (100)
  stat points. Passive EXP goes to the base profession only.

## Wearing

`bukkit/profession/ProfessionWearing` is the single entry point: profession permission
(`mcoriax.mcidentity.profession.*` or `mcoriax.mcidentity.profession.<code>`), swap
cooldown, pending flag, the cancellable `MCProfessionEquipEvent` /
`MCProfessionUnequipEvent`, then `MCIdentityProvider.setActiveProfession` and
`logAction`. The inventory is never touched.

## Definition and Effects

- A profession is one immutable `ProfessionDefinition` (`api/model`). `ProfessionConfigLoader`
  builds it from a file and an add-on builds it in code; both go through
  `MCIdentityProvider#registerProfession`, where the first registration of a code wins.
- `stats`, `stats_random` and all skins but the first are only kept for other plugins.
- `ProfessionEffects` runs the effects a profession names. `IdentityServer#professionChanged`
  starts them on join and on every change, `OnPlayerDeath` once the player is alive again (Folia fires no respawn event),
  `IdentityServer#levelChanged` tells them about a level, and `OnPlayerQuit` and `onDisable` stop them.
  A start always stops what ran before.

## Session

- `ActiveProfessionSession` (a record in `api/model`) holds the online player's worn
  profession, its progress, the stats and the live health, energy and food.
  `common/SessionCache` keeps one per online player UUID. The live values: [[ram-caching-rules#Health, Food and Energy]].
- `MCIdentityProvider#getActiveProfession(UUID)` is the synchronous RAM read the
  add-ons use.
- Update and flush order: [[ram-caching-rules]].
