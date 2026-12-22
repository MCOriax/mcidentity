---
name: 2026-12-22 Optimize Plugin
description: Task record for building MCIdentity from one platform module, moving its shared code to MCLibs, splitting its large classes and fixing three gameplay bugs and lost writes on shutdown; closes with release 6.0.0.
tags:
  - agents/history
  - area/architecture
date: 2026-12-22
---

# Optimize Plugin

**Status:** done, merged through release 6.0.0

## Goal

Less code to maintain with the same behaviour: the build comes from the convention plugin, one platform module is left, code that other MCEngine family plugins also carry comes from the MCLibs plugin, and each class has one responsibility. What the add-on plugins copied from this core becomes a small public type.

## Tasks

| # | Title | Branch | Scope |
|---|---|---|---|
| 1 | Build with the convention plugin only | `build/convention-plugin` | Gradle files, one `platforms/engine` module with the only resources |
| 2 | Use MCLibs and split large classes | `refactor/single-responsibility` | Scheduler, AI tools, central client, textures; experience, stats and listeners; public storage types for add-ons |
| 3 | Fix the stat events | `fix/stat-events` | `MCIdentityStatAddEvent`, the strength bonus priority, the regeneration timer map |
| 4 | Release 6.0.0 | `release/6.0.0` | Version, changelog, human docs, closing this record |

## Progress

### Task 1: build/convention-plugin

- `io.github.mcengine.build-logic` 0.3.0 comes from the Gradle Plugin Portal and supplies the dependencies, `plugin.yml` expansion and the shaded jar that each module configured before.
- `platforms/spigotmc`, `platforms/papermc` and `platforms/foliamc` are gone. Only the engine jar was ever shipped, and their three copies of the resources were identical. The resources and the Folia scheduler moved to `platforms/engine`.
- `common` now exposes `api` to its consumers instead of hiding it.
- `exportJar` and `ENGINE_PLUGIN_JAR_PATH` are gone; the GitHub release ships the jar.
- `./gradlew build` passes, and the engine jar holds the same resources and classes as before apart from the removed entry points.

### Task 2: refactor/single-responsibility

- The scheduler, the `agents` block, the tool contract and registration, head textures, error text and the HTTP client come from MCLibs, which is now a required plugin: [[0005-shared-code-from-mclibs]]. The local copies and their tests are gone.
- `MCIdentityPlugin` in `bukkit` is the only plugin class; `platforms/engine` holds resources only. It replaces the abstract base, `StorageBootstrap` and `ListenerRegistrar`, and listeners get their services from it instead of static holders and `Object` handles in `MCIdentityManager`.
- `MCIdentityStatsListener` is split into `StatsListener` (events) and `IdentityVisuals` (drawing). `ExperienceManager` has one reward lookup for its three award methods; tests written against the old code cover it.
- `DatabaseWorker` and `CentralStorageClient` in `common`, and `DatabaseOptions` and `StorageRetry` in `bukkit`, are public so the add-ons can drop their copies.
- `CentralStorageClient` stays local: the MCLibs client drops running requests on close, and the last writes of a stopping server must arrive.
- A central server URL that is not http or https now disables the plugin with a message, instead of failing each request.

### Task 3: fix/stat-events

- `MCIdentityStatAddEvent` was documented but never fired. `/identity stats add` now fires it before the points are spent, and cancelling it changes nothing.
- The strength bonus changed the damage at `MONITOR`, after other plugins and the victim's own absorption had read it. It is now added at `NORMAL`.
- The healing timer map kept an entry for every player who had ever joined. Quitting drops it.
- `DatabaseWorker.shutdown()` waits up to ten seconds for queued writes. Before, a stopping server lost them, and MongoDB closed its client under them.
- Each fix has a test that failed before it. Found and left: `deal_damage` EXP against another player is computed from 0, see [[known-issues#^pvp-damage-exp]].

### Task 4: release/6.0.0

- `project-version` is 6.0.0, with `wiki/logs/6/0/0/CHANGELOG.md`. A major version: published library classes are gone and MCLibs is required. Add-ons built for 5.x must be rebuilt.
- `./gradlew build` passes. Not run on a live server.
