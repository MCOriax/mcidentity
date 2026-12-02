---
name: Engine Jar Export
description: How the universal MCIdentity engine jar is built and copied to the root build directory and to a local test server.
---

# Engine Jar Export

## What runs

1. `./gradlew :platforms:engine:shadowJar` builds `MCIdentity-{version}.jar`,
   bundling `api`, `common`, `bukkit`, `tools` and the three platform modules.
2. `exportJar` copies it to the root `build/`. Engine's `build` is
   `finalizedBy exportJar`, so `./gradlew build` does this too.
3. When `ENGINE_PLUGIN_JAR_PATH` names an existing directory (a server's
   `plugins/`), `exportJar` also copies the jar there.
4. On start, `MCIdentityEnginePlugin` detects the server and installs the
   matching `PlatformScheduler`.

## Gotchas

* Before copying, `exportJar` deletes jars in the target directory whose names
  start with `mcidentity` (the lowercase `rootProject.name`). The jar it writes
  is named `MCIdentity-...`, so on a case-sensitive file system an old engine
  jar is not removed. Check the `plugins/` directory by hand.
* The engine jar must carry only its own `plugin.yml`. See
  [Gradle Multi-Project Rules](../dependencies/gradle-multi-project-rules.md).
* Boot the jar on SpigotMC, PaperMC and Folia. One jar must run on all three
  with no code change.
