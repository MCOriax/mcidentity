---
name: 2026-12-22 Optimize Plugin
description: Task record for building MCIdentity from one platform module, moving its shared code to MCLibs, splitting its large classes and fixing three gameplay bugs; closes with release 6.0.0.
tags:
  - agents/history
  - area/architecture
date: 2026-12-22
---

# Optimize Plugin

**Status:** in progress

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
