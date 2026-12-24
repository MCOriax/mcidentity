---
name: Folia Threading Model
description: How MCIdentity routes world and player work through the MCLibs PlatformScheduler so the same code runs on SpigotMC, PaperMC and Folia's region threads.
tags:
  - agents/domain
  - area/threading
related:
  - "[[async-first-policy]]"
  - "[Folia Compatibility Check](../skills/folia-compatibility-check/SKILL.md)"
source-paths:
  - bukkit/src/main/java/io/github/mcoriax/mcidentity/bukkit/MCIdentityLifecycle.java
updated: 2026-12-22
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

`PlatformScheduler` and its Bukkit and Folia implementations come from MCLibs
(`io.github.mcengine.mclibs.bukkit.scheduler`). `MCIdentityLifecycle` creates one at enable
time with `PlatformSchedulers.create(this)`, and every class reaches it through
`plugin.scheduler()`. Player work uses `runForEntity(player, task)`, which drops the task
when the player has left, so nothing that must always happen belongs in that task.

## Rules and Invariants

- Never call Bukkit or Folia scheduler APIs directly from plugin logic; go through
  `PlatformScheduler`. ^scheduler-rule
- Any listener or task that mutates world state or inventories must hop back onto the
  `PlatformScheduler` rather than assume a single main thread.
- Database reads and writes stay off the scheduler entirely; see [[async-first-policy]].
- Review new listeners and tasks with [Folia Compatibility Check](../skills/folia-compatibility-check/SKILL.md).
