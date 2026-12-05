---
name: Create Platform Implementation
description: Ordered steps for adding a new target platform module next to SpigotMC, PaperMC and Folia and bundling it into the engine jar. Use when MCIdentity must support another server platform.
tags:
  - agents/skill
  - area/platforms
related:
  - "[[gradle-multi-project-rules]]"
  - "[[folia-threading-model]]"
updated: 2026-12-04
---

# Create Platform Implementation

Outcome: a new `platforms/<name>` module that builds, is checked by the boundary test and ships inside the engine jar.

## When to Use

- Adding a server platform beside `spigotmc`, `papermc` and `foliamc`.

## Prerequisites

- Read [[gradle-multi-project-rules]]; every step below exists because of a rule there.

## Steps

1. **Register the module.** Add `include 'platforms:<name>'` to `settings.gradle` and
   give the module a `build.gradle`, or it is skipped.
2. **Declare dependencies.** `api`, `common` and `bukkit` as `compileOnly`, the server
   API as `compileOnly`, and `testImplementation project(':bukkit')` if the module has tests.
3. **Entry point.** Extend `AbstractMCIdentityPlugin` in package
   `io.github.mcoriax.mcidentity.<name>` and override `createScheduler()`.
4. **Scheduler.** Implement `PlatformScheduler` for the platform's threading model.
   For region-threaded platforms follow [[folia-threading-model]].
5. **Resources.** Ship the module's own `plugin.yml`, `config.yml`, `textures.yml` and
   the 21 default `professions/` files.
6. **Bundle in engine.** Add the module to engine's `implementation` list and its
   `dependsOn` loop in `platforms/engine/build.gradle`, and add the detection branch to
   `MCIdentityEnginePlugin.detectPlatform`.
7. **Boundary test.** Add a row to `PLATFORM_SOURCE_ROOTS` in `ArchitectureBoundaryTest`.
8. **Docs.** Update `wiki/environments/installation.md` and
   `wiki/information/architecture.md`.

## Verification

- Run the full build and confirm it passes:
  ```bash
  ./gradlew build
  ```
- Boot the exported engine jar on the new platform.

## Troubleshooting

> [!failure] The boundary test passes but ignores the new module
> The Gradle `fileTree` glob picks the module up, but the test only reads the roots in
> `PLATFORM_SOURCE_ROOTS`. Add the row (step 7).

> [!failure] The module seems not to exist
> It has no `build.gradle`; the convention plugin skips it silently (step 1).
