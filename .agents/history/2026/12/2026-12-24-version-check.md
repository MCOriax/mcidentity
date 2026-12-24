---
name: Plugin Class and Version Check
description: Left only start and stop in the plugin class, with the API in the provider.
tags:
  - agents/history
date: 2026-12-24
---

# Plugin Class and Version Check

## Plugin Class

- `MCIdentityPlugin` holds only the calls of the server. `MCIdentityLifecycle` starts and stops the parts, as the plugin class did before.
- `getAgentsSettings`, `getAgentsModel` and `getAgentsToken` moved from `MCIdentityPlugin` to `MCIdentityProvider`, on `AgentAccess` of MCLibs. A plugin that called them on the plugin class changes the class.
- Internal classes take `MCIdentityLifecycle` instead of the plugin class, and reach the Bukkit plugin through `plugin()`.
- Compiles against MCLibs 0.5.0, which a server now needs.
