---
name: Event and Audit Log
description: MCIdentity writes its changes to the event and audit log of MCLibs.
tags:
  - agents/history
date: 2026-12-28
---

# Event and Audit Log

The owner asked for a detailed log in every plugin, as MCMultiverse and MCRealm have one.

- `PluginLogs.enable` of MCLibs 0.14.0 records commands, menus, warnings, the start and the stop, and adds `/identity log`, behind `mcoriax.mcidentity.command.log`.
- `IdentityLogEntries` says for each call of `IMCIdentityDB` what it changed. The lifecycle opens the storage through `PluginLogs.of(plugin).observe(...)`, so no caller has to write an entry.
- `ExpEntries` lets one EXP entry through a minute for each player and profession, because EXP changes with every block. `PlayerQueue` keeps the actor of a waiting call.
- MCLibs 0.14.0 is needed now.

## Tests

- `IdentityLogEntriesTest` calls the storage and compares every entry, and fails when a secret reaches one.
- The descriptor tests know the new node.

## Verification

- `./gradlew build` passed on 2026-12-28. Not run on a live server.
