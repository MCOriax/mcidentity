---
name: folia-compatibility-check
description: A review checklist for auditing a new listener or scheduled task for Folia region-threading violations. Use before merging any listener or task that touches world, entity, inventory or storage state.
metadata:
  tags: agents/skill area/threading
  related: "folia-threading-model async-first-policy"
  updated: "2026-12-24"
---

# Check Folia Compatibility

Outcome: a listener or task that is safe on the region threads of Folia, or a list of violations with fixes.

## When to Use

- A Bukkit listener or a scheduled task is new or changed.

## Prerequisites

- Folia has no main thread: each region and each entity has its own. `plugin.scheduler()` returns the MCLibs `PlatformScheduler`, which does the right thing on SpigotMC, PaperMC and Folia.

## Steps

Answer each question with YES or NO for the code under review. For every NO, record the line and the fix.

1. Does it use `plugin.scheduler()` and never `Bukkit.getScheduler()` or `BukkitRunnable`?
2. Does world and block work run on the region that owns the location?
3. Does entity, player and inventory work run through `runForEntity` of that entity?
4. Does it leave entities and blocks outside its own region alone?
5. Are storage calls asynchronous, and does the code go back through the scheduler before it touches the server?
6. Is state that several players share in a concurrent collection?
7. Does it work without `PlayerRespawnEvent`? Folia does not fire it. `OnPlayerDeath` waits until the player is alive instead.
8. Does the task end when the player quits and when the plugin stops?

## Verification

- Every answer is YES, and `./gradlew build` passes.
