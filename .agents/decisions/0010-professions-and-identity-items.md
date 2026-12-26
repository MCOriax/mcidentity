---
name: 0010 Professions and Identity Items
description: Professions and the back button texture are settings, and an identity can own an inventory and an ender chest that MCMultiverse or MCRealm keeps.
tags:
  - agents/decision
date: 2026-12-26
status: accepted
related:
  - "[[0006-professions-come-from-add-ons]]"
  - "[[0009-settings-from-mclibs]]"
---

# 0010 Professions and Identity Items

## Context

The owner wants no plugin to touch files on the disk, only memory and the database. He also wants each identity to own an inventory and an ender chest, with a switch for each, off by default and saved in the database.

## Options

- **Tables of its own for professions or items:** another storage contract on five backends and the central server, for what MCLibs, MCMultiverse and MCRealm already do.
- **Settings of MCLibs and account inventories of MCLibs:** no new table.

## Decision

- `professions` and `textures.back_button` are settings. `MCIdentityProvider#registerProfessions(Map)` takes the values of such a block, also from an add-on.
- `IdentityItems` opens the items through `AccountInventories` of MCLibs, which MCMultiverse and MCRealm implement. The account type is `identity`, the id is the player UUID.
- `identity.inventory` and `identity.enderchest` switch them for the whole server. Off refuses to open and deletes nothing.

## Consequences

- A profession changes after a restart. The switches count at once on the server where they were set.
- MCMultiverse and MCRealm stay optional; without one, opening fails with a message.
- The SQLite file is the only thing this plugin has on the disk.

## Evidence

- `common/.../IdentityItems.java`, `bukkit/.../ProfessionConfigLoader.java`, `bukkit/src/main/resources/settings.yml`
