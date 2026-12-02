---
name: Repository Rules
description: The standing rules for any change in the MCIdentity repository, with links to the files that hold each rule in detail.
---

# Repository Rules

This file lists the rules that apply to every change in this repository. Layout,
commands and entry points live in the
[Repository Map](../wiki/context/repository-map.md). Each rule below names the
file that owns the detail.

## Scope

* **No skills here.** The ability and skill system lives in the standalone
  `MCOriax/mcidentity-skill` add-on, where a skill's data is stored on the
  `ItemStack` persistent data container. Never reintroduce an abilities or skills
  table, model, GUI or command to this plugin.
* **No runes or cosmetics here.** Runes live in `MCOriax/mcidentity-rune`, skins
  and auras in `MCOriax/mcidentity-cosmetic`. Each add-on owns its own tables and
  reads the worn profession through `MCIdentityManager.getActiveProfession(UUID)`.
  Never reintroduce a rune or cosmetic table, model, event, GUI or command here.
  This repository owns professions, stats and session management only.

## Code

* **Module boundaries.** `api` and `common` stay pure Java. See
  [Module Isolation](../architecture/module-isolation.md).
* **Build wiring.** Module scoping, shading and the boundary test inputs are
  load-bearing. See
  [Gradle Multi-Project Rules](../dependencies/gradle-multi-project-rules.md).
* **One universal jar.** Only `platforms:engine` produces a distributed plugin
  jar, with one `plugin.yml`.
* **Storage facade.** All persistence goes through `IMCIdentityDB`. See
  [Storage Abstraction](../architecture/storage-abstraction.md).
* **Async and Folia.** Never block the game thread, and route world or player
  work through `PlatformScheduler`. See
  [Async-First Policy](../performance/async-first-policy.md) and
  [Folia Threading Model](../knowledge/folia-threading-model.md).
* **Bottom-up changes.** Define contracts in `api` before implementing them. See
  [Feature Implementation Steps](../planning/feature-implementation-steps.md).
* **Docs.** A user-facing change updates its `wiki/` page in the same pull
  request. See [Wiki Sync Rules](../docs/wiki-sync-rules.md).

## Verify

A change is verified when `./gradlew build` passes, or `./gradlew :common:test`
when the change is confined to the data layer. Where tests exist is listed in
the [Repository Map](../wiki/context/repository-map.md#where-the-tests-are).

## Version carriers

Never change any of these without explicit approval from the owner.

| Carrier | Where |
|---|---|
| `project-version` | `gradle.properties` |
| Plugin manifest version | `platforms/*/src/main/resources/plugin.yml`, interpolated from `project-version` |
| Gradle wrapper and plugin versions | `gradle/`, `build.gradle`, `settings.gradle` |
| Log directories | `wiki/logs/{Major}/{Minor}/{Patch}/` |
| Git tags `v{Major}.{Minor}.{Patch}` | Created by `.github/workflows/publish.yml`. See [GitHub Packages Publishing](../deploy/github-packages-publishing.md). |

## Blast radius

Every pull request says which of these it is:

* **Engine or cross-platform adjustment.** Touches `bukkit` schedulers or any
  `platforms:*` module, and so the shaded engine jar. Call this out in the pull
  request body.
* **Pure API addition.** Confined to `api` and `common`, with no platform
  impact. Lower risk and reviewable on its own.
