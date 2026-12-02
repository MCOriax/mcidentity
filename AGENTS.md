---
name: Agent Entry File
description: Summary of the MCIdentity repository for agents, with links to the detailed files under .agents/.
---

# MCIdentity

MCIdentity is a Minecraft profession manager for SpigotMC, PaperMC and Folia,
shipped as one universal jar. Each player has one character keyed by their UUID,
wears one profession at a time, and keeps per-profession level, EXP and stats.
Skills, runes and cosmetics are separate add-on repositories.

## Modules

| Module | Role |
|---|---|
| `api` | Pure Java contracts and models. Published. |
| `common` | Storage backends, the central server client, `MCIdentityManager` and `MCIdentityProvider`. Published. |
| `bukkit` | Shared platform core: lifecycle, commands, listeners, events, schedulers. Published. |
| `tools` | MCAgents tool definitions. Bundled, not published. |
| `platforms:spigotmc`, `papermc`, `foliamc` | Per-platform entry points and resources. Bundled into engine. |
| `platforms:engine` | The universal entry point and the only distributed jar. |

## Key boundaries

* `api` and `common` never import a platform type.
* All persistence goes through `IMCIdentityDB`; nothing blocks the game thread.
* World and player work runs through `PlatformScheduler`, so Folia stays safe.
* Never change `project-version` in `gradle.properties` without the owner's approval.

Branching, commits, pull requests and the plan workflow follow the owner's shared
conventions and are not restated in this repository.

## Where to read next

| Need | File |
|---|---|
| Every agent file, by topic | [`.agents/index/root-index.md`](.agents/index/root-index.md) |
| Layout, commands, tests, entry points | [`.agents/wiki/context/repository-map.md`](.agents/wiki/context/repository-map.md) |
| Rules for any change | [`.agents/rules/repository.md`](.agents/rules/repository.md) |
| Build wiring and shading | [`.agents/dependencies/gradle-multi-project-rules.md`](.agents/dependencies/gradle-multi-project-rules.md) |
| Characters, professions and the session cache | [`.agents/knowledge/identity-data-model.md`](.agents/knowledge/identity-data-model.md) |
| Storage backends and queries | [`.agents/architecture/storage-abstraction.md`](.agents/architecture/storage-abstraction.md) |
| Threading on Folia | [`.agents/knowledge/folia-threading-model.md`](.agents/knowledge/folia-threading-model.md) |
| Prior work and decisions | [`.agents/index/memory-index.md`](.agents/index/memory-index.md) |
