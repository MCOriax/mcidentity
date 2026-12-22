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
updated: 2026-12-22
---

# Engine Jar Export

`platforms:engine` produces the only distributed jar.

- `./gradlew :platforms:engine:shadowJar`, or `./gradlew build`, writes
  `platforms/engine/build/libs/MCIdentity-{version}.jar` with `api`, `common`, `bukkit` and
  `tools` inside.
- `platforms/engine/src/main/resources/` holds the only `plugin.yml`, `config.yml`,
  `textures.yml` and default `professions/`. `ProfessionConfigLoader` copies the profession
  files out of the jar by name, so a new default file also needs a row in its list.
- One jar must run on SpigotMC, PaperMC and Folia with no code change. Boot it on all three.
