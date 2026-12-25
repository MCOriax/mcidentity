# Changelog: 7.4.0

**Released:** 2026-12-25

Fixes from a security check of the plugin. EXP can no longer be farmed without limit, and a storage error can no longer reset a player.

## Fixed

- When the storage cannot be read at a join, the player gets a message and plays without a profession until they join again. Before, they could fall back to level 1.
- Placing and breaking the same ore or log gives no EXP, also when a piston moved it.
- Taking a potion, crafting, trading, repairing or cutting gives EXP only when an item is really made and taken.
- Leaving and joining no longer heals. Health, food and energy stay as they were.
- Armor counts once, golden hearts are used up, and healing potions heal the profession health.
- Fighting gives EXP only for real mobs: not for players, armor stands, pets, or mobs of spawners and eggs.
- Many small actions can no longer be repeated for endless EXP, such as milking, reading a disc, shield blocks or berries.
- Two servers that share one database no longer overwrite each other's EXP, levels and stats.
- When EXP cannot be saved, MCIdentity keeps it and tries again every 5 minutes and when the server stops. Commands and menus say when a change was not saved.

## Added

- Other plugins can change several stats in one step with `MCIdentityProvider#changeStats`.

## Changed

- MySQL and PostgreSQL connections are encrypted when the database can do it. The new key `ssl: true` also checks its certificate.
- The central server must have an `https` address, unless it runs on the same machine. An issued key (`mcc_...`) signs each request and is never sent.

## Upgrading

Needs MCLibs 0.7.0 or newer. Update MCLibs first, then replace the jar and restart.
With `database.type: central`, update the central server to 1.1.0 first. With an older one, stat points cannot be spent.
