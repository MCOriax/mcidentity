---
name: Feature Implementation Steps
description: The bottom-up order in which a new MCIdentity feature moves through api, common, bukkit, tools and the platform modules. Use when starting any feature that crosses modules.
tags:
  - agents/skill
  - area/features
related:
  - "[[module-isolation]]"
  - "[[wiki-sync-rules]]"
updated: 2026-12-04
---

# Feature Implementation Steps

Outcome: a feature built from contracts up, so each layer is reviewable before the next.

## When to Use

- A change adds or extends behaviour across more than one module.

## Steps

1. **`api`.** Add or extend interfaces and models (`api`, `api/model`, `api/db`). No
   implementation, no platform types ([[module-isolation]]).
2. **`common`.** Add persistence in every backend behind `IMCIdentityDB`, and expose
   what callers need through `MCIdentityProvider`.
3. **`bukkit`.** Wire commands, listeners, events and scheduler tasks. Update the
   session first and flush async ([[ram-caching-rules]]).
4. **`tools`.** If MCAgents should see the feature, extend `IdentityToolPort` and the
   tool classes.
5. **Docs.** Update the matching `wiki/` page ([[wiki-sync-rules]]).

## Verification

```bash
./gradlew build
```

Then boot the engine jar on SpigotMC, PaperMC and Folia.
