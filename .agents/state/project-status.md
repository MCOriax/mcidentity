---
name: Project Status
description: Current state of the MCIdentity repository, including implemented capabilities, build and test health, and versions, as last verified.
tags:
  - agents/state
updated: 2026-12-28
---

# Project Status

> [!abstract] Snapshot
> MCIdentity is at `project-version` 8.0.1. It needs the MCLibs plugin at runtime. The build and tests pass. 8.0.1 has not been run on a live server.

## Implemented Capabilities

- Character per player keyed by player UUID with one worn profession: complete, see [[identity-data-model]]
- Storage backends SQLite, MySQL, PostgreSQL, MongoDB and the central REST server: complete, see [[storage-abstraction]]
- RAM session cache, EXP ledger and asynchronous writes, safe with several servers on one storage: complete, see [[ram-caching-rules]]
- Universal jar for SpigotMC, PaperMC and Folia from `build/libs/`: complete, see [[server-jar-export]]
- Professions from the settings and from add-ons; none ships in the jar: complete, see [[0010-professions-and-identity-items]]
- Inventory and ender chest of an identity, off by default: complete, see [[0010-professions-and-identity-items]]
- One API file, with professions, effects and EXP actions from other plugins: complete, see [[0007-one-api-file]]
- Published skills for users of the plugin in `skills/`: complete, see [[wiki-sync-rules]]
- Storage helpers shared with the add-ons: complete, see [[0005-shared-code-from-mclibs]]
- MCAgents tool definitions with permission nodes in `tools/`: complete, see [[repository-map]]
- Publish and Release workflows: complete, see [[ci-pipeline]]
- `/identity version check` and one check after every server start, through `PluginVersions` of MCLibs.
- `/identity ask` and `/identity chat`, and settings in the database of MCLibs: complete, see [[0009-settings-from-mclibs]]
- `/identity log`, and every change in the event and audit log of MCLibs: complete, see [[2026-12-28-event-and-audit-log]]

## Build and Test Health

| Check | Command | Last Result | Verified |
|-------|---------|-------------|----------|
| Full build and tests | `./gradlew build` | passed | 2026-12-28 |

Where the tests are: [[repository-map#Where the Tests Are]].

## Versions and Environment

- `project-version` 8.0.1, `project-group` `io.github.mcoriax`: `gradle.properties`
- Gradle 9.9.4: `gradle/wrapper/gradle-wrapper.properties`
- Java 25 toolchain, provisioned by the foojay resolver: `settings.gradle`, see [[java-25-toolchain]]
- Build logic plugin `io.github.mcengine.build-logic` 0.6.0: `build.gradle`

## Last Change

- [[2026-12-28-event-and-audit-log|Event and Audit Log]]
