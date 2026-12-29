---
name: Identity Data Model
description: The MCIdentity character model covering one character per player keyed by the player UUID, its stats, the RAM session and the displays of add-ons.
tags:
  - agents/domain
  - area/professions
related:
  - "[[ram-caching-rules]]"
  - "[[0004-key-characters-by-player-uuid]]"
source-paths:
  - api/src/main/java/io/github/mcoriax/mcidentity/api/
  - common/src/main/java/io/github/mcoriax/mcidentity/common/SessionCache.java
  - common/src/main/java/io/github/mcoriax/mcidentity/common/DisplayRegistry.java
updated: 2026-12-30
---

# Identity Data Model

One character per player, keyed by the player UUID.

- `player_stats` holds the unspent stat points and the nine stats (`energy`, `health`,
  `food`, `strength`, `defense`, `wisdom`, `luck`, `agility`, `resilience`).
- `/identity stats add` spends points with one `changeStats` call through `commands/utils/UpdateIdentityStats`, which
  fires the cancellable `MCIdentityStatAddEvent` first. `common` is pure Java, so
  `MCIdentityProvider.addStat` cannot fire it.
- `StatCombatListener` applies strength and agility; a dodge fires `MCIdentityDodgeEvent`, because an add-on
  cannot tell a dodge from another cancelled hit.

## Session

- `IdentitySession` (a record in `api/model`) holds the online player's stats and live health, energy and food.
  `common/SessionCache` keeps one per online player UUID. The live values: [[ram-caching-rules#Health, Food and Energy]].
- Update order: [[ram-caching-rules]].

## Displays

An add-on registers an `IdentityDisplay`. `visual/DisplayTexts` puts its action bar part before health, food and
energy, and its tag before the name. Without any tag, names are left to other plugins.
