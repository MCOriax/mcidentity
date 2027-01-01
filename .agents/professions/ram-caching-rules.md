---
name: RAM Caching Rules
description: How the online player's session and storage work together, and where health is kept.
tags:
  - agents/domain
  - area/professions
related:
  - "[[identity-data-model]]"
  - "[[async-first-policy]]"
source-paths:
  - common/src/main/java/io/github/mcoriax/mcidentity/common/SessionCache.java
  - common/src/main/java/io/github/mcoriax/mcidentity/common/PlayerCharacters.java
updated: 2026-12-30
---

# RAM Caching Rules

Storage decides what a player has. The session in RAM shows it.

## Update Order

1. **Stats and set values.** `PlayerCharacters` puts them into the session after storage accepted them. Stats change
   by an amount (`changeStats`), all or nothing. A write of a total (`updateStats`) is only for a value somebody decided.
2. **Order per player.** `OrderedPlayerDB` starts a call for a player only after the call before it ended, because the
   MySQL and PostgreSQL backends run four calls at once. `inOneTurn` runs several calls as one.
3. **Failure.** A failed call changes nothing in RAM; see [[safe-degradation]].

## Health, Food and Energy

- The session holds the only health. `StatsListener` takes the final damage (after armor and
  absorption) from it, and the vanilla bar gets damage only when nothing is left. Healing goes
  into the session too, scaled from the bar. `IdentityVisuals` draws the bar.
- `LiveValues` keeps the three values in the player's Persistent Data Container on quit and
  on plugin stop, so leaving does not heal. They are not shared between servers.

## Combat Order

The strength bonus is added at `NORMAL`, dodges and shields resolve at `HIGH`, and the player's session takes the
damage at `HIGHEST`. An add-on that needs the damage listens at `HIGH`. A `MONITOR` handler never changes the event.

## Cache Discipline

- Reads prefer the cache; cold reads query the backend asynchronously and populate the cache.
