---
name: Plugin Class and Version Check
description: Only start and stop left in the plugin class, and a version check from the repository tags.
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

## Version Check

- `/identity version check`, node `mcoriax.mcidentity.command.version` (op), and one check after every server start. Both come from `PluginVersions.enable` of MCLibs, called once the command is registered.
- The running version is `version` of `plugin.yml`, which Gradle fills from `project-version`. The repository is `website` of `plugin.yml`. No Java file names a version.
