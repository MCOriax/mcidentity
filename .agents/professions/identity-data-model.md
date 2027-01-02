---
name: Identity Data Model
description: The MCIdentity character model covering one character per player keyed by identity keys, its stats, the RAM session and the displays of add-ons.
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

Stats belong to identity keys ([[0012-identity-keys-own-stats]]).

- `identity_keys` holds who wears the key (`worn_by`, unique), the unspent stat points and the nine stats (`energy`, `health`,
  `food`, `strength`, `defense`, `wisdom`, `luck`, `agility`, `resilience`).
- `/identity stats add` spends points with one `changeStats` call through `commands/utils/UpdateIdentityStats`, which
  fires the cancellable `MCIdentityStatAddEvent` first. `common` is pure Java, so
  `MCIdentityProvider.addStat` cannot fire it.
- `StatCombatListener` applies strength and agility; a dodge fires `MCIdentityDodgeEvent`, because an add-on
  cannot tell a dodge from another cancelled hit.

## Session

- `IdentitySession` (a record in `api/model`) holds the worn key, its stats and live health, energy and food.
  `common/SessionCache` keeps one per online player UUID. The live values: [[ram-caching-rules#Health, Food and Energy]].
- A player without a key has no session; `isLoaded` still knows them.
- `common/PlayerCharacters` wears and unwears; `bukkit/key/KeyWearing` moves the item after the storage answered, so
  no key is lost.
- Update order: [[ram-caching-rules]].

## Displays

An add-on registers an `IdentityDisplay`. `visual/DisplayTexts` puts its action bar part before health, food and
energy, and its tag before the name. Without any tag, names are left to other plugins.
