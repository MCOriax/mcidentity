---
name: Project Status
description: Current state of the MCIdentity repository, including implemented capabilities, build and test health, and versions, as last verified.
tags:
  - agents/state
updated: 2026-12-23
---

# Project Status

> [!abstract] Snapshot
> MCIdentity is at `project-version` 6.0.0. It needs the MCLibs plugin at runtime. The build and tests pass; 6.0.0 has not been run on a live server.

## Implemented Capabilities

- Character per player keyed by player UUID with one worn profession: complete, see [[identity-data-model]]
- Storage backends SQLite, MySQL, PostgreSQL, MongoDB and the central REST server: complete, see [[storage-abstraction]]
- RAM session cache with asynchronous writes: complete, see [[ram-caching-rules]]
- Universal jar for SpigotMC, PaperMC and Folia from `platforms/engine`: complete, see [[engine-jar-export]]
- Professions from the `professions/` folder and from add-ons; none ships in the jar: complete, see [[0006-professions-come-from-add-ons]]
- Storage helpers shared with the add-ons: complete, see [[0005-shared-code-from-mclibs]]
- MCAgents tool definitions with permission nodes in `tools/`: complete, see [[repository-map]]
- Publish and Release workflows: complete, see [[ci-pipeline]]

## Build and Test Health

| Check | Command | Last Result | Verified |
|-------|---------|-------------|----------|
| Full build and tests | `./gradlew build` | passed | 2026-12-23 |

Where the tests are: [[repository-map#Where the Tests Are]].

## Versions and Environment

- `project-version` 6.0.0, `project-group` `io.github.mcoriax`: `gradle.properties`
- Gradle 9.5.0: `gradle/wrapper/gradle-wrapper.properties`
- Java 25 toolchain, provisioned by the foojay resolver: `settings.gradle`, see [[java-25-toolchain]]
- Build logic plugin `io.github.mcengine.build-logic` 0.3.0: `build.gradle`

## Last Change

- [[2026-12-23-extension-professions|Extension Professions]]
