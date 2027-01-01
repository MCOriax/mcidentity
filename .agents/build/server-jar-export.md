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
updated: 2026-12-30
---

# Server Jar Export

`bukkit` produces the only distributed jar.

- `./gradlew :bukkit:shadowJar`, or `./gradlew build`, writes
  `build/libs/MCIdentity-{version}.jar` with `api`, `common`, `bukkit` and
  `tools` inside.
- `bukkit/src/main/resources/` holds the only `plugin.yml` and
  `settings.yml`.
- One jar must run on SpigotMC, PaperMC and Folia with no code change. Boot it on all three.
