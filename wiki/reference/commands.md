# Commands & Permissions

[← Back to README](../../README.md)

## Commands

- `/identity`: Open the main Identity GUI. Slot 0 opens the profession list; slot 4 shows the worn profession, its level and EXP, and your unspent stat points.
- `/identity help`: Show the commands you may use.
- `/identity wiki`: Send clickable links to the project wiki (`https://mcoriax.github.io` and `https://mcoriax.gitlab.io`).
- `/identity check`: Show the worn profession, its level and EXP, your stat points, and all nine stats.
- `/identity wear <profession>`: Wear a profession. Tab completion lists only the professions you may wear. Refused while the swap cooldown runs, while another change is in progress, or when a listener cancels `MCProfessionEquipEvent`.
- `/identity unwear`: Take off the worn profession and return to the base `player` profession. Fires the cancellable `MCProfessionUnequipEvent`.
- `/identity stats` or `/identity stats get`: View your unspent stat points.
- `/identity stats add <stat_type> <amount>`: Spend stat points on `energy`, `health`, `food`, `strength`, `defense`, `wisdom`, `luck`, `agility`, or `resilience` (for example `/identity stats add food 5`).
- `/identity version check`: Check for a newer version, see [Version check](#version-check).

## Ask the AI

| Command | Permission | What it does |
| --- | --- | --- |
| `/identity ask <text>` | `mcoriax.mcidentity.command.ask` | Asks the AI one question or gives it one task. |
| `/identity chat [text]` | `mcoriax.mcidentity.command.chat` | Starts a conversation. Write in the chat, and type `exit` to end it. |

These need MCAgents and MCAgentsChat. The AI gets only the tools of this plugin that you may use yourself, so an answer
costs few tokens. It asks before it changes something, as your `/agents mode` says. Wait for an answer before you send
the next message. Everyone has both permissions.
Changing settings also needs `mcoriax.mcidentity.command.settings`, which operators have.

## Permissions

Every sub-command checks its own node. Every node defaults to `true`, except the one of the
version check. `/help`, tab
completion and the command itself all read the same node, so a player is neither shown nor
allowed a sub-command they lack.

| Command | Node | Default |
|---|---|---|
| `/identity` | `mcoriax.mcidentity.command.use` | `true` |
| `/identity help` | `mcoriax.mcidentity.command.help` | `true` |
| `/identity wiki` | `mcoriax.mcidentity.command.wiki` | `true` |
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
