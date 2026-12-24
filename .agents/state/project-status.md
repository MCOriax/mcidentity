---
name: Project Status
description: Current state of the MCIdentity repository, including implemented capabilities, build and test health, and versions, as last verified.
tags:
  - agents/state
updated: 2026-12-24
---

# Project Status

> [!abstract] Snapshot
> MCIdentity is at `project-version` 7.1.0. It needs the MCLibs plugin at runtime. The build and tests pass. Neither 7.1.0 nor the provider API on `refactor/provider-api` has been run on a live server.

## Implemented Capabilities

- Character per player keyed by player UUID with one worn profession: complete, see [[identity-data-model]]
- Storage backends SQLite, MySQL, PostgreSQL, MongoDB and the central REST server: complete, see [[storage-abstraction]]
- RAM session cache with asynchronous writes: complete, see [[ram-caching-rules]]
- Universal jar for SpigotMC, PaperMC and Folia from `platforms/engine`: complete, see [[engine-jar-export]]
- Professions from the `professions/` folder and from add-ons; none ships in the jar: complete, see [[0006-professions-come-from-add-ons]]
- One API file, with professions, effects and EXP actions from other plugins: complete, not released, see [[0007-one-api-file]]
- Published skills for users of the plugin in `skills/`: complete, not released, see [[wiki-sync-rules]]
- Storage helpers shared with the add-ons: complete, see [[0005-shared-code-from-mclibs]]
- MCAgents tool definitions with permission nodes in `tools/`: complete, see [[repository-map]]
- Publish and Release workflows: complete, see [[ci-pipeline]]
- `/identity version check` and one check after every server start, through `PluginVersions` of MCLibs.

## Build and Test Health

| Check | Command | Last Result | Verified |
|-------|---------|-------------|----------|
| Full build and tests | `./gradlew build` | passed | 2026-12-24 |

Where the tests are: [[repository-map#Where the Tests Are]].

## Versions and Environment

- `project-version` 7.1.0, `project-group` `io.github.mcoriax`: `gradle.properties`
- Gradle 9.9.4: `gradle/wrapper/gradle-wrapper.properties`
- Java 25 toolchain, provisioned by the foojay resolver: `settings.gradle`, see [[java-25-toolchain]]
- Build logic plugin `io.github.mcengine.build-logic` 0.4.1: `build.gradle`

## Last Change

- [[2026-12-24-version-check|Plugin Class and Version Check]]
