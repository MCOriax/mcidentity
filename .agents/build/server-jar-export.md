---
name: Server Jar Export
description: How the universal MCIdentity server jar is built, what it contains and where it is written.
tags:
  - agents/domain
  - area/build
related:
  - "[[gradle-multi-project-rules]]"
source-paths:
  - bukkit/
updated: 2026-12-26
---

# Server Jar Export

`bukkit` produces the only distributed jar.

- `./gradlew :bukkit:shadowJar`, or `./gradlew build`, writes
  `build/libs/MCIdentity-{version}.jar` with `api`, `common`, `bukkit` and
  `tools` inside.
- `bukkit/src/main/resources/` holds the only `plugin.yml`, `settings.yml`
  and `textures.yml`. It ships no profession: [[0006-professions-come-from-add-ons]].
- One jar must run on SpigotMC, PaperMC and Folia with no code change. Boot it on all three.
