# Commands & Permissions

[← Back to README](../../README.md)

## Commands

- `/identity`: Open the main Identity GUI. Slot 0 opens the profession list; slot 4 shows the worn profession, its level and EXP, and your unspent stat points.
- `/identity help`: Show the commands you may use.
- `/identity inventory [page]`: Open the inventory of your identity. `/identity enderchest [page]` opens its ender chest. Both are off until an operator switches them on, see [Inventory and ender chest](#inventory-and-ender-chest).
- `/identity inventory set <true|false>` and `/identity enderchest set <true|false>`: Switch them on or off for every identity. Works in the console too.
- `/identity check`: Show the worn profession, its level and EXP, your stat points, and all nine stats.
- `/identity wear <profession>`: Wear a profession. Tab completion lists only the professions you may wear. Refused while the swap cooldown runs, while another change is in progress, or when a listener cancels `MCProfessionEquipEvent`.
- `/identity unwear`: Take off the worn profession and return to the base `player` profession. Fires the cancellable `MCProfessionUnequipEvent`.
- `/identity stats` or `/identity stats get`: View your unspent stat points.
- `/identity stats add <stat_type> <amount>`: Spend stat points on `energy`, `health`, `food`, `strength`, `defense`, `wisdom`, `luck`, `agility`, or `resilience` (for example `/identity stats add food 5`).
- `/identity version check`: Check for a newer version, see [Version check](#version-check).

## Inventory and ender chest

Every identity can own an inventory and an ender chest, apart from what the player carries. MCMultiverse or MCRealm
keeps the items, so one of the two must be installed. Both are **off** at first, and each has its own switch:

```
/identity inventory set true
/identity enderchest set false
```

The choice is for every identity and is saved in the database of MCLibs. It counts at once on this server, and after a
restart on other servers that share the database. Switching a storage off keeps the items: they are back when it is on
again.

## Ask the AI

| Command | Permission | What it does |
| --- | --- | --- |
| `/identity ask <text>` | `mcoriax.mcidentity.command.ask` | Asks the AI one question or gives it one task. |
| `/identity chat [text]` | `mcoriax.mcidentity.command.chat` | Starts a conversation. Write in the chat, and type `exit` to end it. |

These need MCAgents and MCAgentsChat. The AI gets only the tools of this plugin that you may use yourself, so an answer
costs few tokens. It asks before it changes something, as your `/agents mode` says. Wait for an answer before you send
the next message. Everyone has both permissions.
Changing settings also needs `mcoriax.mcidentity.command.settings`, which operators have.

## Event and audit log

MCIdentity writes what happens to the log of MCLibs. `/identity log events` shows it, and `/identity log audit` shows who changed what.
Both need `mcoriax.mcidentity.command.log`, which operators have. Whoever has it can also ask the AI, with `/identity ask`.

| Entry | Log | What it says |
| --- | --- | --- |
| `profession.changed` | event | A player put a profession on or took it off. |
| `level.changed` | event | A profession reached another level: the level before and after. |
| `exp.changed` | event | A profession gained EXP. At most one entry a minute for each player and profession. It says where the EXP started, so nothing is lost. |
| `stats.changed` | event | Stat points were spent, or single stats changed. |
| `progress.set` | audit | A level or EXP was set. |
| `stats.set` | audit | All stats were set. |

Every use of a command, every menu a player opens, every use of an AI tool, each changed setting, failed and slow
database calls, warnings, the start and the stop are written too. The log never holds chat, passwords, tokens, keys,
addresses, coordinates or items. [The log of every plugin](https://github.com/MCEngine/mclibs/blob/master/wiki/guides/logs.md)
explains the filters and how long entries are kept.

## Permissions

Every sub-command checks its own node. Every node defaults to `true`, except the ones of the
version check and the two `set` commands. `/help`, tab
completion and the command itself all read the same node, so a player is neither shown nor
allowed a sub-command they lack.

| Command | Node | Default |
|---|---|---|
| `/identity` | `mcoriax.mcidentity.command.use` | `true` |
| `/identity help` | `mcoriax.mcidentity.command.help` | `true` |
| `/identity inventory [page]` | `mcoriax.mcidentity.command.inventory` | `true` |
| `/identity enderchest [page]` | `mcoriax.mcidentity.command.enderchest` | `true` |
| `/identity inventory set` | `mcoriax.mcidentity.command.inventory.set` | `op` |
| `/identity enderchest set` | `mcoriax.mcidentity.command.enderchest.set` | `op` |
| `/identity check` | `mcoriax.mcidentity.command.check` | `true` |
| `/identity stats [get\|add]` | `mcoriax.mcidentity.command.stats` | `true` |
| `/identity wear` | `mcoriax.mcidentity.command.wear` | `true` |
| `/identity unwear` | `mcoriax.mcidentity.command.unwear` | `true` |
| `/identity version check` | `mcoriax.mcidentity.command.version` | `op` |

### Wearing a profession

| Node | Grants | Default |
|---|---|---|
| `mcoriax.mcidentity.profession.*` | Wearing every profession | `true` |
| `mcoriax.mcidentity.profession.<code>` | Wearing one profession, such as `mcoriax.mcidentity.profession.miner` | not declared |

The base `player` profession needs no node. To limit a group to some professions, set
`mcoriax.mcidentity.profession.*: false` for that group and grant the single nodes.

### Parent node

- `mcoriax.mcidentity.*` (`op`): every command node, every AI tool node, and
  `mcoriax.mcidentity.profession.*`.

## Version check

`/identity version check` compares the running version with the newest `v{version}` tag of
[MCOriax/mcidentity](https://github.com/MCOriax/mcidentity) and tells you the result. The plugin does the same
once after every server start, and writes the result to the server log. A `/reload` does not
repeat it. The command needs `mcoriax.mcidentity.command.version`, which operators have by default.
