# Commands & Permissions

[← Back to README](../../README.md)

## Commands

- `/identity`: Show the help.
- `/identity help`: Show the commands you may use.
- `/identity inventory [page]`: Open the inventory of your identity. `/identity enderchest [page]` opens its ender chest. Both are off until an operator switches them on, see [Inventory and ender chest](#inventory-and-ender-chest).
- `/identity inventory set <true|false>` and `/identity enderchest set <true|false>`: Switch them on or off for every identity. Works in the console too.
- `/identity check`: Show your stat points, and all nine stats.
- `/identity stats` or `/identity stats get`: View your unspent stat points.
- `/identity stats add <stat_type> <amount>`: Spend stat points on `energy`, `health`, `food`, `strength`, `defense`, `wisdom`, `luck`, `agility`, or `resilience` (for example `/identity stats add food 5`).
- `/identity version check`: Check for a newer version, see [Version check](#version-check).

## Inventory and ender chest

Without MCMultiverse or MCRealm these commands are not in help or tab completion, and typing one answers `Plugin MCRealm or MCMultiverse isn't installed.`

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
| `stats.changed` | event | Stat points were spent, or single stats changed. |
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
| `/identity version check` | `mcoriax.mcidentity.command.version` | `op` |

### Parent node

- `mcoriax.mcidentity.*` (`op`): every command node and every AI tool node.

## Version check

`/identity version check` compares the running version with the newest `v{version}` tag of
[MCOriax/mcidentity](https://github.com/MCOriax/mcidentity) and tells you the result. The plugin does the same
once after every server start, and writes the result to the server log. A `/reload` does not
repeat it. The command needs `mcoriax.mcidentity.command.version`, which operators have by default.
