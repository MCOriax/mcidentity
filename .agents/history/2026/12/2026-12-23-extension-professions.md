---
name: 2026-12-23 Extension Professions
description: Task record for moving the 21 example professions out of the core and letting add-ons register professions; closes with release 6.1.0.
tags:
  - agents/history
  - area/professions
date: 2026-12-23
---

# Extension Professions

**Status:** done, merged through release 6.1.0

## Goal

The core holds the profession system, and an add-on brings the professions: [[0006-professions-come-from-add-ons]].

## Tasks

| # | Title | Branch |
|---|---|---|
| 1 | Let add-ons register professions | `feat/extension-professions` |
| 2 | Describe every package | `docs/package-info` |
| 3 | Release 6.1.0 | `release/6.1.0` |

## Progress

### Task 1: feat/extension-professions

- `MCIdentityPlugin#registerProfessions(File)` is new. `ProfessionConfigLoader` reads any folder and leaves reserved codes as they are.
- The 21 files left `platforms/engine/src/main/resources/professions/` for the MCIdentityProfessionExamples add-on.
- Storage starts on the first tick instead of inside `onEnable`, so the professions of add-ons are stored in the same start-up.
- `ProfessionConfigLoaderTest` covers a whole file, a reserved code and a missing folder. `./gradlew build` passes.

### Task 2: docs/package-info

- Every package has a `package-info.java`.

### Task 3: release/6.1.0

- `project-version` is 6.1.0, minor because existing servers keep their files. Not run on a live server.
