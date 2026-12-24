---
name: feature-implementation-steps
description: The bottom-up order in which a new MCIdentity feature moves through api, common, bukkit, tools and the docs. Use when starting any feature that crosses modules.
metadata:
  tags: agents/skill area/features
  related: "module-isolation wiki-sync-rules"
  updated: "2026-12-24"
---

# Implement a Feature

Outcome: a feature built from the contracts up, so each layer can be reviewed before the next.

## When to Use

- A change adds or extends behaviour in more than one module.

## Prerequisites

- Professions, stats and sessions belong here. Skills, runes and cosmetics are separate add-ons and never come back into this repository.
- `project-version` in `gradle.properties` changes only when the owner approved it.

## Steps

1. **`api`.** Add or extend models in `api/model`, the storage contract `api/db/IMCIdentityDB`, or `api/effect`. No implementation and no platform type.
2. **`common`.** Do the storage in every backend behind `IMCIdentityDB` (`common/db` and `common/central`). Put the logic in a class of its own and add a function to `MCIdentityProvider` that only calls it. No platform type.
3. **`bukkit`.** Wire commands, listeners, events and tasks. They reach data only through `plugin.provider()`. Change the session in RAM first and let storage follow; never wait for a future on a game thread. World, player and inventory work runs through `plugin.scheduler()`.
4. **`platforms/engine`.** Add a command or permission to `plugin.yml` and a setting to `config.yml`. There is no Java here.
5. **`tools`.** When MCAgents should see the feature, extend `IdentityToolPort` and the tool classes. `BukkitIdentityToolPort` in `bukkit` implements the port.
6. **Docs, in the same commit.** The page in `wiki/` that describes it (`reference/commands.md`, `reference/api.md`, `reference/bukkit-events.md`, `reference/database.md`, `guides/custom-exp.md` or `environments/env.md`), and the file in `skills/` when another plugin or a profession file can use it.

## Verification

```bash
./gradlew build
```

Then start the jar `platforms/engine/build/libs/MCIdentity-{version}.jar` on SpigotMC, PaperMC and Folia.
