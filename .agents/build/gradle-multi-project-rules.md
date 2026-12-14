---
name: Gradle Multi-Project Rules
description: Constraints for the MCIdentity Gradle multi-project build, covering module scoping, the compileOnly rule for bundled modules, the publishing gate, the silent no-build.gradle skip, engine shading, the configuration cache and the boundary test inputs.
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
  - api/build.gradle
  - common/build.gradle
  - bukkit/build.gradle
  - tools/build.gradle
  - platforms/
updated: 2026-12-04
---

# Gradle Multi-Project Rules

Constraints for the Gradle multi-project build (`settings.gradle`,
`rootProject.name = mcidentity`). Eight projects, one direction:
`api ← common ← bukkit ← platforms:{spigotmc, papermc, foliamc} ← platforms:engine`,
with `tools` standing apart and pulled in by `bukkit` (`compileOnly`) and engine.

Human-facing module and build descriptions: `wiki/information/architecture.md` and
`wiki/information/project-structure.md`. This file holds only the constraints a change
must not break.

## A Module Without a build.gradle Is Skipped

The root `build.gradle` applies the `io.github.mcengine.build-logic` convention
plugin, which configures only subprojects that have their own build file. This
is what keeps the `platforms/` container out of the build — Gradle creates
an implicit project for every path segment in an `include 'platforms:foliamc'`
statement, and that project has no build file.

**A module without a `build.gradle` is skipped silently, not rejected.** It can
sit on disk, be listed in `settings.gradle`, and contribute nothing. When a
module behaves as if it does not exist, check for the build file first. Any new
module needs one.

## Module Rules

* `api` and `common` are pure Java. They must not depend on any platform API.
  The rule and its rationale live in [[module-isolation]]; do not restate them here.
* `bukkit` is the shared platform core; `platforms:*` modules extend it.
* `bukkit` is the **only** module that re-exposes its siblings — `api project(':api')`
  and `api project(':common')`. Do not add `api` or `implementation` scoping to
  a module below it. The scoping each module uses is deliberate:

  | Module | Sibling scoping | Why |
  |---|---|---|
  | `api` | none (leaf) | Published library, `java-library`. |
  | `common` | `compileOnly project(':api')` | Must not drag `api` into consumers. |
  | `bukkit` | `api` on `:api` and `:common` | The one re-exposer. |
  | `platforms:spigotmc`, `:papermc`, `:foliamc` | `compileOnly` on all three | They are bundled into engine. |
  | `tools` | none (leaf) | Pure Java; `bukkit` takes it `compileOnly` so the published `bukkit` does not drag it in. |
  | `platforms:engine` | `implementation` on `api`, `common`, `bukkit`, `tools` and the three platforms | It is the shaded artifact. |

## Platform APIs

* Server platform APIs — Spigot, Paper, Folia — must ALWAYS be declared as
  `compileOnly`. They are provided by the running server at runtime and must
  never be bundled.
* The PostgreSQL and MongoDB drivers are `compileOnly` too, and are fetched by
  the server at runtime from the `libraries:` list in each `plugin.yml`. SQLite
  and MySQL drivers ship with Spigot and Paper, so only those two are listed.
* **The same `compileOnly` rule applies to the shared modules, not only to
  platform APIs.** The three platform modules declare `api`, `common`, and
  `bukkit` as `compileOnly` precisely because they are bundled into the
  universal jar. Promoting one to `api` or `implementation` ships a second copy
  of every class in the final artifact.
* **`compileOnly` does not reach the test classpath.** Each platform module
  therefore adds `testImplementation project(':bukkit')` explicitly, because
  `bukkit` is what re-exposes `api` and `common`. Removing that line breaks the
  platform tests' compilation, not the main one.
* `platforms:engine` compiles against the **Folia API only**. Folia declares
  the `org.spigotmc:spigot-api` capability and so provides every Bukkit, Paper,
  and Folia type the bundled schedulers reference. Declaring all three at once
  is a mutually exclusive capability conflict that Gradle rejects. Platform
  detection is runtime reflection, so no compile-time Paper or Spigot
  dependency is needed.

## Publishing

* Only `api`, `common` and `bukkit` reach GitHub Packages. The convention
  plugin's `publishedModules` list defaults to exactly those three, and the root
  `build.gradle` does not change it, so `tools` and the platform modules are
  never published. Platform code ships only inside the engine jar.
* The convention plugin publishes each module as
  `${rootProject.name}-${project.name}` (for example `mcidentity-api`). That
  qualification is load-bearing: without it the core and an add-on would both
  publish a colliding `io.github.mcoriax:api`.
* The release procedure and credentials are in [Publish a Release](../skills/publish-release/SKILL.md).

## Shading

* The `platforms:engine` module is responsible for shading. It bundles the
  `spigotmc`, `papermc`, and `foliamc` modules into one universal jar.
* All four platform modules set `jar { enabled = false }` and rely on
  `shadowJar` with `archiveClassifier.set('')` and `mergeServiceFiles()`.
* Strictly exclude duplicate `plugin.yml` files during shading — the engine jar
  carries only its own `plugin.yml`. The rule keeps a descriptor only when its
  path starts with engine's own `sourceSets.main.output.resourcesDir`; every
  copy from a dependency jar is excluded. The usual way to break this is a new
  resource whose name collides with one in a dependency jar, and the failure
  surfaces at server start rather than at build time.
* The three platform `shadowJar`s are wired as explicit `dependsOn` of engine's
  `compileJava` and `shadowJar`. They must stay explicit: the platforms disable
  their thin jar, so the shadow jar is the only artifact Gradle can supply, and
  task heuristics do not guarantee the order.
* **No relocations are configured.** The shadow is a plain
  `configurations = [project.configurations.runtimeClasspath]` merge. Bundled
  classes keep their original coordinates, which is correct here because every
  bundled module is part of this plugin and is not shared with another plugin on
  the server. If a shaded dependency is ever added that *is* shared — a library
  another plugin also ships — it must be relocated, because today nothing is.

## The Configuration Cache Degrades Silently

`org.gradle.configuration-cache=true` is set in `gradle.properties`. A build
script that captures a `Project`, a `FileTree` or a `Configuration` in a closure,
or that uses `File.copyTo` or `File.delete` inside a task action, does not fail:
the cache entry is discarded and every build gets slower. Capture plain values at
configuration time, as engine's `ownResourcesDir` does, and use `java.nio.file`
in task actions.

## ArchitectureBoundaryTest Is Wired Into the Build Graph

`ArchitectureBoundaryTest` in `common` reads the source files of `bukkit` and
`platforms:*` — none of which are on its compile classpath — and fails the build
when one of them names a storage internal. `common/build.gradle` declares those
trees as `inputs.files(...)` on the `test` task for exactly this reason.

* **Never drop the `inputs.files(...)` block.** Without it Gradle treats the
  test as up to date after the first run and a newly introduced boundary
  violation never executes. The failure mode is silence.
* **Adding a platform module needs a new row in the test's own
  `PLATFORM_SOURCE_ROOTS` array.** The Gradle `fileTree` glob
  (`platforms/*/src/main/java/**/*.java`) picks a new module up automatically,
  so the task re-runs — and passes, while not reading the new module. A green
  boundary test is not evidence that a new module was checked.
* When the test fires, the fix is to add what the caller needs to
  `MCIdentityProvider` — never to relax the rule.

## Adding a Module

The ordered steps for a new platform module are in [Create Platform Implementation](../skills/create-platform-implementation/SKILL.md).
Every step there exists because of a rule in this file.
