---
name: 0004 Key Characters by Player UUID
description: A player has one character keyed by the player UUID and wears one profession at a time.
tags:
  - agents/decision
date: 2026-11-14
status: superseded
related:
  - "[[identity-data-model]]"
  - "[[ram-caching-rules]]"
---

# 0004 Key Characters by Player UUID

## Context

Earlier versions kept several identities per player, each with its own UUID, items, inventory and enderchest.

## Decision

Version 5.0.0 removed identity UUIDs, identity items, aliases and the isolated inventory. Every personal record binds to the player UUID, and a player wears one profession at a time.

## Consequences

Add-ons read the worn profession with `IdentityProvider#getActiveProfession(UUID)`. The player keeps the vanilla inventory and enderchest. Equip and unequip fire `MCProfessionEquipEvent` and `MCProfessionUnequipEvent`.

## Evidence

- [[2026-11-14-profession-wearing]]
- `api/`, `common/`
