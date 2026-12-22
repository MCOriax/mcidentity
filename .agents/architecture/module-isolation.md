---
name: Module Isolation
description: The constraint keeping api and common pure Java, with Minecraft types confined to bukkit and the engine module, and how ArchitectureBoundaryTest enforces it.
tags:
  - agents/domain
  - area/architecture
related:
  - "[[gradle-multi-project-rules]]"
  - "[[storage-abstraction]]"
source-paths:
  - api/
  - common/
  - common/src/test/java/io/github/mcoriax/mcidentity/common/ArchitectureBoundaryTest.java
updated: 2026-12-22
---

# Module Isolation

`api` and `common` are pure Java; every Minecraft type stays in `bukkit` and `platforms:engine`.

## Rules and Invariants

- `api` and `common` must never import a Bukkit, Paper, Spigot or Folia type. ^pure-java-rule
- All Minecraft-specific logic is confined to the `bukkit` module and the
  `platforms:engine` entry point.
- If core logic seems to need a Minecraft type, invert the dependency: expose a pure
  abstraction from `api` or `common` and implement it in `bukkit`.
- `common` may use the pure-Java MCLibs libraries (`plugin-libs-api`,
  `plugin-libs-common`), never `plugin-libs-bukkit`.
- Threading belongs to the `PlatformScheduler` abstraction in `bukkit/scheduler`, not
  to `common`. See [[folia-threading-model]].

## Why

- Keeps the data layer and contracts unit-testable without a running server.
- Lets the same core run unchanged on SpigotMC, PaperMC and Folia.

## Enforcement

`ArchitectureBoundaryTest` in `common` reads the `bukkit` and `platforms:engine` sources and
fails when one of them names a storage internal. How it is wired into the build is in
[[gradle-multi-project-rules#ArchitectureBoundaryTest Is Wired Into the Build Graph]].
