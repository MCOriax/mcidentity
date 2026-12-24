---
name: Gradle Multi-Project Rules
description: How the MCIdentity Gradle build is configured, what the convention plugin supplies, and the constraints on module scoping, publishing, bundling and the boundary test inputs.
tags:
  - agents/domain
  - area/build
related:
  - "[[module-isolation]]"
  - "[[engine-jar-export]]"
source-paths:
  - settings.gradle
  - build.gradle
  - gradle.properties
  - common/build.gradle
  - bukkit/build.gradle
  - platforms/engine/build.gradle
updated: 2026-12-22
---

# Gradle Multi-Project Rules

Five modules, one direction: `api ← common ← bukkit ← platforms:engine`, with `tools`
standing apart and pulled in by `bukkit` (`compileOnly`) and engine.

## Structure

| Path | Role |
|---|---|
| `settings.gradle` | Includes the five modules and applies foojay-resolver 1.0.0. The convention plugin comes from the Gradle Plugin Portal, with no login. |
| `build.gradle` | Applies `io.github.mcengine.build-logic` 0.4.1 and sets `mcengineBuild.pluginName` and, for the MCLibs libraries, `packageRepositories`. |
| `common`, `bukkit`, `platforms/engine` `build.gradle` | Only what that module adds: dependencies and test inputs. `api` and `tools` need no build file. |
| `gradle.properties` | `project-group`, `git-org-name`, `git-repository`, `project-version`. |

The convention plugin supplies group and version, the Java 25 toolchain, UTF-8, the
server repositories, the Spigot API in `bukkit` and the Folia API in the engine, JUnit,
`plugin.yml` expansion, GitHub Packages publishing and the shaded engine jar. Do not
configure any of these again in a module.

## Rules and Invariants

- `api`, `common` and `tools` are pure Java. See [[module-isolation]].
- `common` exposes `api`; `bukkit` exposes `api` and `common`. `tools` stays `compileOnly`
  in `bukkit`, so the published `bukkit` never names an unpublished module.
- Server APIs and database drivers are `compileOnly`. MCLibs lists the drivers
  in its `plugin.yml`, so the server provides them. Compile against the version MCLibs lists.
- Only `api`, `common` and `bukkit` are published, as `mcidentity-{module}`.
- The MCLibs libraries (`io.github.mcengine:plugin-libs-*`) are `compileOnly`: the MCLibs
  plugin, a hard dependency in `plugin.yml`, provides them. Never shade or copy them.
- Every supported server provides Gson, so it is never shaded. This `plugin.yml` has no `libraries` block.
- Bundled classes keep their packages. If a library another plugin also ships is ever
  bundled, relocate it.
- `org.gradle.configuration-cache=true` is on. A build script that captures a `Project` or
  a `Configuration` in a task action does not fail; the cache is dropped silently.

## ArchitectureBoundaryTest Is Wired Into the Build Graph

`ArchitectureBoundaryTest` in `common` reads the sources of `bukkit` and
`platforms/engine`, which are not on its classpath. `common/build.gradle` declares them as
`inputs.files(...)` of the `test` task, and `bukkit/build.gradle` declares `plugin.yml`
and `config.yml` the same way for `PermissionsTest` and `PluginDescriptorTest`.

- **Never drop these inputs.** Without them Gradle treats the test as up to date, and a new
  violation is never checked.
- When the test fires, add what the caller needs to `MCIdentityProvider`; never relax the rule.
