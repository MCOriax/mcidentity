# Changelog: 8.1.0

**Released:** 2026-12-28

MCIdentity keeps an event log and an audit log.

## Added

- `/identity log events` shows what happened, and `/identity log audit` who changed what, with filters for the player, the type, the severity, the time and the server. Both need `mcoriax.mcidentity.command.log`, which operators have. Whoever has it can also ask the AI, with `/identity ask`.
- Entries of MCIdentity itself:
  - `profession.changed`: A player put a profession on or took it off.
  - `level.changed`: A profession reached another level: the level before and after.
  - `exp.changed`: A profession gained EXP. At most one entry a minute for each player and profession. It says where the EXP started, so nothing is lost.
  - `stats.changed`: Stat points were spent, or single stats changed.
  - `progress.set`: A level or EXP was set.
  - `stats.set`: All stats were set.
- Every use of a command, every menu, every use of an AI tool, each changed setting, failed and slow database calls, warnings, the start and the stop are recorded too.

The log never holds chat, passwords, tokens, keys, addresses, coordinates or items.

## Upgrading

Stop the server, update MCLibs to 0.14.0 or newer, replace the jar and start the server. Permissions you set stay as they are. With `database.type: central` in MCLibs, the central server needs 1.8.0 or newer.
