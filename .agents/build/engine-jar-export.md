---
name: Engine Jar Export
description: How the universal MCIdentity engine jar is built and copied to the root build directory and to a local test server, and the pitfalls of that copy.
tags:
  - agents/domain
  - area/build
related:
  - "[[gradle-multi-project-rules]]"
source-paths:
  - platforms/engine/build.gradle
  - platforms/engine/
updated: 2026-12-04
---

# Engine Jar Export

`platforms:engine` produces the only distributed jar and copies it out after every build.

## Flow

1. `./gradlew :platforms:engine:shadowJar` builds `MCIdentity-{version}.jar`, bundling
   `api`, `common`, `bukkit`, `tools` and the three platform modules.
2. `exportJar` copies it to the root `build/`. Engine's `build` is
   `finalizedBy exportJar`, so `./gradlew build` does this too.
3. When the `ENGINE_PLUGIN_JAR_PATH` environment variable names an existing directory
   (a server's `plugins/`), `exportJar` also copies the jar there.
4. On start, `MCIdentityEnginePlugin` detects the server and installs the matching
   `PlatformScheduler`.

## Rules and Invariants

> [!warning] Old jars on case-sensitive file systems
> Before copying, `exportJar` deletes jars in the target directory whose names start
> with `mcidentity` (the lowercase `rootProject.name`). The jar it writes is named
> `MCIdentity-...`, so on a case-sensitive file system an old engine jar is not
> removed. Check the `plugins/` directory by hand.

- The engine jar must carry only its own `plugin.yml`. See
  [[gradle-multi-project-rules#Shading]].
- One jar must run on SpigotMC, PaperMC and Folia with no code change. Boot it on all three.
