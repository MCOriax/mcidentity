---
name: Repository Map
description: Orientation for an agent opening the MCIdentity repository, covering what lives where, the build and test commands, the test locations, the entry points and the generated paths.
tags:
  - agents/domain
  - area/architecture
related:
  - "[[repository-rules]]"
  - "[[gradle-multi-project-rules]]"
source-paths:
  - settings.gradle
  - build.gradle
  - api/
  - common/
  - bukkit/
  - tools/
  - platforms/
updated: 2026-12-04
---

# Repository Map

What lives where in MCIdentity, how to build and test it, and where the entry points are.

## What Lives Where

| Path | What it is |
|---|---|
| `api/` | Pure Java contracts and models (`IdentityProvider`, `IMCIdentityDB`, `api/model`). No Minecraft types. Published. |
| `common/` | The data layer: storage backends in `common/db`, the central server client in `common/central`, `DatabaseFactory`, `SessionCache`, `MCIdentityManager` and `MCIdentityProvider`. Published. |
| `bukkit/` | The shared platform core: lifecycle, commands, listeners, events, schedulers, permissions and the `agents` config block. Published. |
| `tools/` | Pure Java MCAgents tool definitions and their reflective adapter, read through `IdentityToolPort`, which `bukkit` implements. Bundled into engine, not published. |
| `platforms/spigotmc/`, `papermc/`, `foliamc/` | Per-platform entry points and resources. Bundled into engine, not published. |
| `platforms/engine/` | The universal entry point, one class plus a `plugin.yml`. Produces the only distributed jar. |
| `.github/workflows/` | `publish.yml` and `release.yml`. See [[ci-pipeline]]. |
| `.devcontainer/` | `Dockerfile` and `devcontainer.json` for a development container. |
| `wiki/` | Human documentation, indexed by `wiki/INDEX.md`. |

Packages are `io.github.mcoriax.mcidentity.<module>`. The version is
`project-version` in `gradle.properties`.

### Intentional Duplication

Each of `spigotmc`, `papermc` and `foliamc` carries its own `plugin.yml`,
`config.yml`, `textures.yml` and 21 default `professions/` YAML files. They are
copies on purpose: each platform module ships standalone defaults. Do not
deduplicate them. `platforms/engine/` ships only a `plugin.yml`.

## Build, Test, Run

Use the committed wrapper, never a system `gradle`. The build runs on Gradle
9.5.0 (`gradle/wrapper/gradle-wrapper.properties`) with a Java 25 toolchain (see
[[java-25-toolchain]]). Shared build logic comes from the
`io.github.mcengine.build-logic` convention plugin applied in the root `build.gradle`.

| Command | What it does |
|---|---|
| `./gradlew build` | Compiles every module and runs the whole test suite. |
| `./gradlew :common:test` | The data-layer suite, including `ArchitectureBoundaryTest`. Fastest useful check. |
| `./gradlew :platforms:engine:shadowJar` | Builds the universal shaded jar. |
| `./gradlew :platforms:engine:exportJar` | Copies that jar out. See [[engine-jar-export]]. |
| `./gradlew clean` | Deletes the root `build/` only, not each module's. |

Publishing is covered in [Publish a Release](../skills/publish-release/SKILL.md).

### Where the Tests Are

| Module | Test classes |
|---|---|
| `common` | 18, including `ArchitectureBoundaryTest`, `DatabaseFactoryTest` and `StatKeysTest` |
| `tools` | 3 |
| `bukkit` | 2, `AgentsSettingsTest` and `PermissionsTest` (which also reads the `plugin.yml` files) |
| `platforms/spigotmc` | 1 |
| `platforms/papermc` | 1 |
| `platforms/foliamc` | 2 |

`api` and `platforms/engine` have no tests. A change there is verified by
compilation and by `ArchitectureBoundaryTest`.

## Entry Points

| Class | Module | Role |
|---|---|---|
| `AbstractMCIdentityPlugin` | `bukkit` | The shared bootstrap. Owns the lifecycle order and the `createScheduler()` hook. Delegates profession files to `ProfessionConfigLoader`, storage start-up to `StorageBootstrap`, and the command and listeners to `ListenerRegistrar`. |
| `MCIdentityPlugin` | `platforms/spigotmc`, `platforms/papermc` | Installs `BukkitPlatformScheduler`. |
| `MCIdentityPlugin` | `platforms/foliamc` | Installs `FoliaPlatformScheduler`. |
| `MCIdentityEnginePlugin` | `platforms/engine` | The universal entry point. `detectPlatform` probes Folia, then Paper, then falls back to Spigot, by reflection. |

`${version}` and `${name}` in each `plugin.yml` are interpolated by
`processResources`. Never edit the version in a `plugin.yml` by hand.

The main type for third-party plugins is `MCIdentityProvider` in `common`. Read
`wiki/reference/api.md` before changing its surface.

## Generated Paths

`build/`, every `**/build/`, `.gradle/`, `**/out/` and `/bin/` are build or IDE
output and are ignored by git. There is no checked-in generated source.

## Build Traps

The silent module skip, the `compileOnly` rule, the single `plugin.yml`, the
configuration cache and the boundary test inputs are described in
[[gradle-multi-project-rules]].
