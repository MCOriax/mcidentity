---
name: Project Status
description: Current state of the MCIdentity repository, including implemented capabilities, build and test health, and versions, as last verified.
tags:
  - agents/state
updated: 2026-12-04
---

# Project Status

> [!abstract] Snapshot
> MCIdentity is at `project-version` 5.0.1 on `master`. The agent docs were rebuilt on 2026-12-04; no code changed in that run.

## Implemented Capabilities

- Character per player keyed by player UUID with one worn profession: complete, see [[identity-data-model]]
- Storage backends SQLite, MySQL, PostgreSQL, MongoDB and the central REST server: complete, see [[storage-abstraction]]
- RAM session cache with asynchronous writes: complete, see [[ram-caching-rules]]
- Universal jar for SpigotMC, PaperMC and Folia from `platforms/engine`: complete, see [[engine-jar-export]]
- MCAgents tool definitions with permission nodes in `tools/`: complete, see [[repository-map]]
- Publish and Release workflows: complete, see [[ci-pipeline]]

## Build and Test Health

| Check | Command | Last Result | Verified |
|-------|---------|-------------|----------|
| Full build and tests | `./gradlew build` | not run | 2026-12-04 |
| Data-layer tests and boundary test | `./gradlew :common:test` | not run | 2026-12-04 |
| Universal jar | `./gradlew :platforms:engine:shadowJar` | not run | 2026-12-04 |

Test sources exist in `common` (17 test classes), `bukkit` (2), `tools` (3), `platforms/spigotmc` (1), `platforms/papermc` (1) and `platforms/foliamc` (2). `api` and `platforms/engine` have none.

## Versions and Environment

- `project-version` 5.0.1, `project-group` `io.github.mcoriax`: `gradle.properties`
- Gradle 9.5.0: `gradle/wrapper/gradle-wrapper.properties`
- Java 25 toolchain, provisioned by the foojay resolver: `settings.gradle`, see [[java-25-toolchain]]
- Build logic plugin `io.github.mcengine.build-logic` 0.1.0: `build.gradle`
- Latest remote tag: `v5.0.1`

## Last Change

- [[2026-12-04-update-agent-docs|2026-12-04 Update Agent Docs]]
