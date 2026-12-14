---
name: Folia Threading Model
description: How MCIdentity routes world and player work through the PlatformScheduler abstraction so the same code runs on SpigotMC, PaperMC and Folia's region threads.
tags:
  - agents/domain
  - area/threading
related:
  - "[[async-first-policy]]"
  - "[Folia Compatibility Check](../skills/folia-compatibility-check/SKILL.md)"
source-paths:
  - bukkit/src/main/java/io/github/mcoriax/mcidentity/bukkit/scheduler/
  - platforms/foliamc/src/main/java/io/github/mcoriax/mcidentity/foliamc/scheduler/
updated: 2026-12-04
---

# Folia Threading Model

Folia replaces the single main thread with region threads; MCIdentity hides this behind `PlatformScheduler`.

## Folia Schedulers

- **RegionScheduler**: runs a task on the region owning a location or chunk. Use for
  world and block mutations.
- **EntityScheduler**: runs a task tied to one entity, following it across regions.
  Use for player inventory, stats and profession state.
- **GlobalRegionScheduler**: runs region-independent tasks. Use sparingly.

## Structure

| Path | Role |
|---|---|
| `bukkit/scheduler/PlatformScheduler` | The abstraction all plugin code schedules through. |
| `bukkit/scheduler/Schedulers` | The registry holding the scheduler installed at enable time. |
| `bukkit/scheduler/BukkitPlatformScheduler` | SpigotMC and PaperMC implementation (classic main thread). |
| `platforms/foliamc/.../scheduler/FoliaPlatformScheduler` | Folia region-aware implementation. |

## Rules and Invariants

- Never call Bukkit or Folia scheduler APIs directly from plugin logic; go through
  `PlatformScheduler`. ^scheduler-rule
- Any listener or task that mutates world state or inventories must hop back onto the
  `PlatformScheduler` rather than assume a single main thread.
- Database reads and writes stay off the scheduler entirely; see [[async-first-policy]].
- Review new listeners and tasks with [Folia Compatibility Check](../skills/folia-compatibility-check/SKILL.md).
