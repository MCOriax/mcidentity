---
name: Feature Implementation Steps
description: The bottom-up order in which a new MCIdentity feature moves through api, common, bukkit and the platform modules.
---

# Feature Implementation Steps

Build a feature from contracts up, so each layer is reviewable before the next.

1. **`api`.** Add or extend interfaces and immutable models (`api`,
   `api/model`, `api/db`). No implementation, no platform types.
2. **`common`.** Add persistence in every backend behind `IMCIdentityDB`, and
   expose what callers need through `MCIdentityProvider`.
3. **`bukkit`.** Wire commands, listeners, events and scheduler tasks. Update
   the session first and flush async (see [RAM Caching Rules](../performance/ram-caching-rules.md)).
4. **`tools`.** If MCAgents should see the feature, extend `IdentityToolPort`
   and the tool classes.
5. **Verify.** `./gradlew build`, then boot the engine jar on SpigotMC, PaperMC
   and Folia.
6. **Docs.** Update the matching `wiki/` page (see [Wiki Sync Rules](../docs/wiki-sync-rules.md)).
