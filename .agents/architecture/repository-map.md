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
updated: 2026-12-30
---

# Repository Map

What lives where in MCIdentity, how to build and test it, and where the entry points are.

## What Lives Where

| Path | What it is |
|---|---|
| `api/` | Pure Java contracts and models (`IMCIdentityDB`, `api/model`, `api/display`). No Minecraft types. Published. |
| `common/` | `MCIdentityProvider`, the one API file, and the classes that do its work: `PlayerCharacters`, `SessionCache`, `DisplayRegistry`, `OrderedPlayerDB`, storage backends and the central client. Published. |
| `bukkit/` | The shared platform core: the plugin class, commands, listeners, events, permissions, and `config/DatabaseOptions` and `storage/StorageRetry`, which the add-ons use too. Published. Holds `plugin.yml` and the setting defaults (`DefaultSettings`), and builds the server jar. |
| `tools/` | Pure Java AI tools on the MCLibs agent contract, read through `IdentityToolPort`, which `bukkit` implements. Bundled into the server jar, not published. |
| `.github/workflows/` | `publish.yml` and `release.yml`. See [[ci-pipeline]]. |
| `.devcontainer/` | `Dockerfile` and `devcontainer.json` for a development container. |
| `skills/` | Published skills for server owners and developers of other plugins. |
| `wiki/` | Human documentation, indexed by `wiki/INDEX.md`. |

Packages are `io.github.mcoriax.mcidentity.<module>`. The version is
`project-version` in `gradle.properties`.

## Build, Test, Run

Use the committed wrapper, never a system `gradle`. The build runs on Gradle
9.9.4 (`gradle/wrapper/gradle-wrapper.properties`) with a Java 25 toolchain (see
[[java-25-toolchain]]). Shared build logic comes from the
`io.github.mcengine.build-logic` convention plugin applied in the root `build.gradle`.

| Command | What it does |
|---|---|
| `./gradlew build` | Compiles every module and runs the whole test suite. |
| `./gradlew :common:test` | The data-layer suite, including `ArchitectureBoundaryTest`. Fastest useful check. |
| `./gradlew :bukkit:shadowJar` | Builds the universal shaded jar. See [[server-jar-export]]. |
| `./gradlew clean` | Deletes the root `build/` only, not each module's. |

Publishing is covered in [Publish a Release](../skills/publish-release/SKILL.md).

### Where the Tests Are

| Module | Test classes |
|---|---|
| `common` | including `ArchitectureBoundaryTest`, `DatabaseFactoryTest` and `StatKeysTest` |
| `tools` | `IdentityToolsTest` |
| `bukkit` | `PluginDescriptorTest` and `PermissionsTest` also read `plugin.yml` |

`api` has no tests. A change in `api` is verified by compilation.

## Entry Points

`MCIdentityLifecycle` in `bukkit` is what the plugin class starts on every server. It owns the start and
stop order and holds the services that commands and listeners use: the MCLibs scheduler, `IdentityVisuals` and
`StorageRetry`. `BukkitIdentityServer` does the server work of the provider (`IdentityServer`).

## What Lives Where

| Path | What it is |
|---|---|
| `api/` | Pure Java contracts and models (`IMCIdentityDB`, `api/model`, `api/display`). No Minecraft types. Published. |
| `common/` | `MCIdentityProvider`, the one API file, and the classes that do its work: `PlayerCharacters`, `SessionCache`, `DisplayRegistry`, `OrderedPlayerDB`, storage backends and the central client. Published. |
| `bukkit/` | The shared platform core: the plugin class, commands, listeners, events, permissions, and `config/DatabaseOptions` and `storage/StorageRetry`, which the add-ons use too. Published. Holds `plugin.yml` and the setting defaults (`DefaultSettings`), and builds the server jar. |
| `tools/` | Pure Java AI tools on the MCLibs agent contract, read through `IdentityToolPort`, which `bukkit` implements. Bundled into the server jar, not published. |
| `.github/workflows/` | `publish.yml` and `release.yml`. See [[ci-pipeline]]. |
| `.devcontainer/` | `Dockerfile` and `devcontainer.json` for a development container. |
| `skills/` | Published skills for server owners and developers of other plugins. |
| `wiki/` | Human documentation, indexed by `wiki/INDEX.md`. |

Packages are `io.github.mcoriax.mcidentity.<module>`. The version is
`project-version` in `gradle.properties`.

## Build, Test, Run

Use the committed wrapper, never a system `gradle`. The build runs on Gradle
9.9.4 (`gradle/wrapper/gradle-wrapper.properties`) with a Java 25 toolchain (see
[[java-25-toolchain]]). Shared build logic comes from the
`io.github.mcengine.build-logic` convention plugin applied in the root `build.gradle`.

| Command | What it does |
|---|---|
| `./gradlew build` | Compiles every module and runs the whole test suite. |
| `./gradlew :common:test` | The data-layer suite, including `ArchitectureBoundaryTest`. Fastest useful check. |
| `./gradlew :bukkit:shadowJar` | Builds the universal shaded jar. See [[server-jar-export]]. |
| `./gradlew clean` | Deletes the root `build/` only, not each module's. |

Publishing is covered in [Publish a Release](../skills/publish-release/SKILL.md).

### Where the Tests Are

| Module | Test classes |
|---|---|
| `common` | including `ArchitectureBoundaryTest`, `DatabaseFactoryTest` and `StatKeysTest` |
| `tools` | `IdentityToolsTest` |
| `bukkit` | `PluginDescriptorTest` and `PermissionsTest` also read `plugin.yml` |

`api` has no tests. A change in `api` is verified by compilation.

## Entry Points

`MCIdentityLifecycle` in `bukkit` is what the plugin class starts on every server. It owns the start and
stop order and holds the services that commands and listeners use: the MCLibs scheduler,
`ExperienceManager`, `PassiveExpService`, `IdentityVisuals` and `StorageRetry`.
`ProfessionConfigLoader` reads the professions of the settings, the core's own and those an add-on passes
to `MCIdentityProvider#registerProfessions`; `BukkitIdentityServer` does the server work of the
provider (`IdentityServer`); and `ExpListeners` lists the listeners
that award EXP.

`${version}` and `${name}` in `plugin.yml` are interpolated by
`processResources`. Never edit the version there by hand.

`MCIdentityProvider` in `common` is the API for third-party plugins, registered with the
services manager at the end of `onEnable`. `wiki/reference/api.md` describes it for people.

## Generated Paths

`build/`, every `**/build/`, `.gradle/`, `**/out/` and `/bin/` are build or IDE
output and are ignored by git. There is no checked-in generated source.

## Build Traps

The module scoping rules, the configuration cache and the test inputs are described in
[[gradle-multi-project-rules]].
