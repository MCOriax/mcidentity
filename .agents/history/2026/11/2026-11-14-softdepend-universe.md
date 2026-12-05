---
name: 2026-11-14 Soft Dependency on MCMultiverse and MCRealm
description: Task record for listing MCMultiverse and MCRealm under softdepend in every MCIdentity plugin.yml, so they enable first when installed; closes with release 5.0.1.
tags:
  - agents/history
  - area/platforms
date: 2026-11-14
---

# 2026-11-14 Soft Dependency on MCMultiverse and MCRealm

**Status:** done, merged through release 5.0.1

*Opened on project version 5.0.0; closed on 5.0.1.*

## Goal

MCMultiverse and MCRealm create the shared `accounts` table that every MCPlugins plugin
keyed by `account_type` + `account_uuid` points its foreign keys at. Every plugin in the
family lists both under `softdepend`, so when either is installed it enables first and
the load order is the same across the family. Neither is required.

## Objective

* Every platform `plugin.yml` (engine, spigotmc, papermc, foliamc) lists `MCMultiverse`
  and `MCRealm` under `softdepend`, keeping the existing entries. `MCAgents` stays.
* No code calls either plugin, so the build gains no dependency on their jars.
* MCIdentity stores nothing keyed by `account_type` + `account_uuid`, so it does not create
  the shared `accounts` table.
* The SonarCloud fixes merged since 5.0.0 (#150, #151) ship in this release and are in
  its changelog.
* `./gradlew build` passes; Publish and Release are green on 5.0.1.

## Decisions taken while the owner was away

| Question | Choice |
|---|---|
| Adopt the shared `accounts` table | No. Checked every table and collection: none is keyed by `account_type` + `account_uuid`. |
| Version | `5.0.1`: a load-order hint only; nothing changes for an installed server. |

## Tasks

| # | Title | Branch | PR |
|---|---|---|---|
| 1 | Record the plan | `plan/softdepend-universe` | #152 |
| 2 | Soft depend on MCMultiverse and MCRealm | `chore/softdepend-universe` | #153 |
| 3 | Release 5.0.1 | `release/5.0.1` | #154 |

## Progress

### Task 1 — plan/softdepend-universe

Record opened. Nothing built yet.

### Task 2 — chore/softdepend-universe

* All four platform `plugin.yml` list `MCMultiverse` and `MCRealm` under `softdepend`,
  keeping every existing entry. `wiki/reference/agent-tools.md` quotes the full list.
* No table or collection is keyed by `account_type` + `account_uuid`, so the shared
  `accounts` table is not adopted.
* `./gradlew build` passes locally.

### Task 3 — release/5.0.1

* Set `project-version=5.0.1` and added `wiki/logs/5/0/1/CHANGELOG.md`, listed in the logs index.
* The chain merges in order #152 to #154; merging #154 runs Publish, then Release.
