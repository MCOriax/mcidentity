---
name: Repository Rules
description: The standing rules for any change in the MCIdentity repository (scope against the add-ons, version carriers, blast radius), with links to the files that own each technical rule.
tags:
  - agents/domain
  - area/architecture
related:
  - "[[repository-map]]"
  - "[[module-isolation]]"
source-paths:
  - gradle.properties
  - bukkit/
updated: 2026-12-24
---

# Repository Rules

The rules that apply to every change in this repository. Each technical rule links the
file that owns its detail. Layout and commands are in [[repository-map]].

## Scope

- **No skills here.** The ability and skill system lives in the separate
  `mcidentity-skills` add-on. Never reintroduce an abilities or skills table, model,
  GUI or command to this plugin. The root folder `skills/` holds instructions for AI
  agents and has nothing to do with it.
- **No runes or cosmetics here.** Runes live in the `mcidentity-rune` add-on, skins and
  auras in the `mcidentity-cosmetic` add-on. Each add-on reads the worn profession
  through `MCIdentityProvider#getActiveProfession(UUID)`. Never reintroduce a rune or
  cosmetic table, model, event, GUI or command here.
- This repository owns professions, stats and session management only. The items of an identity
  are kept by MCMultiverse or MCRealm: [[0010-professions-and-identity-items]].

^scope-rules

## Code

- **Module boundaries.** `api` and `common` stay pure Java. See [[module-isolation]].
- **Build wiring.** Module scoping, shading and the boundary test inputs are
  load-bearing. See [[gradle-multi-project-rules]].
- **One universal jar.** Only `bukkit` produces a distributed plugin jar,
  with one `plugin.yml`.
- **One API file.** `MCIdentityProvider` only delegates; its logic lives in the class behind
  it, and nothing in `bukkit` bypasses it. See [[0007-one-api-file]].
- **Storage facade.** All persistence goes through `IMCIdentityDB`. See
  [[storage-abstraction]].
- **Shared code.** The scheduler, the AI contract, head textures, the central client and
  error text come from MCLibs (`io.github.mcengine.mclibs`). Never copy or shade them.
- **Async and Folia.** Never block the game thread, and route world or player work
  through `PlatformScheduler`. See [[async-first-policy]] and [[folia-threading-model]].
- **Bottom-up changes.** Define contracts in `api` before implementing them. See
  [Feature Implementation Steps](../skills/feature-implementation-steps/SKILL.md).
- **Docs.** A user-facing change updates its `wiki/` page in the same pull request.
  See [[wiki-sync-rules]].

## Verify

A change is verified when `./gradlew build` passes, or `./gradlew :common:test` when
the change is confined to the data layer. Test locations are in
[[repository-map#Where the Tests Are]]. No workflow runs tests on a push or pull
request; see [[ci-pipeline]].

## Version Carriers

Never change any of these without explicit approval from the owner.

| Carrier | Where |
|---|---|
| `project-version` | `gradle.properties` |
| Plugin manifest version | `bukkit/src/main/resources/plugin.yml`, interpolated from `project-version` |
| Gradle wrapper and plugin versions | `gradle/`, `build.gradle`, `settings.gradle` |
| Log directories | `wiki/logs/{Major}/{Minor}/{Patch}/` |
| Git tags `v{Major}.{Minor}.{Patch}` | Created by `.github/workflows/publish.yml`. See [Publish a Release](../skills/publish-release/SKILL.md). |

^version-carriers

## Blast Radius

Every pull request says which of these it is:

- **Server jar or cross-platform adjustment.** Touches scheduling or resources in `bukkit`. Call this out in the pull
  request body.
- **Pure API addition.** Confined to `api` and `common`, with no platform impact.
  Lower risk and reviewable on its own.
