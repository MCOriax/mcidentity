---
name: Engine Jar Export
description: How the universal MCIdentity engine jar is built, what it contains and where it is written.
tags:
  - agents/domain
  - area/build
related:
  - "[[gradle-multi-project-rules]]"
source-paths:
  - platforms/engine/
updated: 2026-12-23
---

# Engine Jar Export

`platforms:engine` produces the only distributed jar.

- `./gradlew :platforms:engine:shadowJar`, or `./gradlew build`, writes
  `platforms/engine/build/libs/MCIdentity-{version}.jar` with `api`, `common`, `bukkit` and
  `tools` inside.
- `platforms/engine/src/main/resources/` holds the only `plugin.yml`, `config.yml`
  and `textures.yml`. It ships no profession: [[0006-professions-come-from-add-ons]].
- One jar must run on SpigotMC, PaperMC and Folia with no code change. Boot it on all three.
