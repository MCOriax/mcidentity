---
name: Professions in the Database, Identity Inventories
description: Professions and textures became settings, each identity can own an inventory and an ender chest, and the wiki command is gone.
tags:
  - agents/history
date: 2026-12-26
---

# Professions in the Database, Identity Inventories

- The folder `professions/` and `textures.yml` are gone. Both are settings: [[0010-professions-and-identity-items]].
- `registerProfessions` takes a map instead of a folder.
- `/identity inventory` and `/identity enderchest`, with `set <true|false>`, and three new functions of the provider.
- `/identity wiki` was removed.

## Verification

- 166 tests pass on Java 21 against the current MCLibs sources. Not run on a live server.
