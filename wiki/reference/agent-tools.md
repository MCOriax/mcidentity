# MCAgents Tools

[← Back to README](../../README.md)

When the [MCAgents](https://github.com/MCPaimon/mcagents) plugin is installed,
MCIdentity registers four tools with it, so a player chatting with an AI in game can ask about their identity key.

## The tools

| Tool | What it does | Node | Default |
|---|---|---|---|
| `mcidentity_get_my_stats` | Reads the caller's stats, live health, energy and food, and unspent stat points. | `mcoriax.mcidentity.tool.mcidentity_get_my_stats` | `true` |
| `mcidentity_unwear_my_key` | Takes the caller's own key off and hands them the item. | `mcoriax.mcidentity.tool.mcidentity_unwear_my_key` | `true` |
| `mcidentity_give_key` | Gives new keys to an online player. Takes `player` and `amount` (1 to 64). | `mcoriax.mcidentity.tool.mcidentity_give_key` | `op` |
| `mcidentity_set_drop_on_death` | Turns `drop_on_death` on or off. Takes `enabled`. | `mcoriax.mcidentity.tool.mcidentity_set_drop_on_death` | `op` |

MCAgents offers a player only the tools they are OP for or hold the node of, and checks the node again when the tool
runs. The first two act only on the caller, who must be an online player. `mcoriax.mcidentity.tool.*` grants the tools
with a `true` default.

## MCAgents is optional

MCAgents is a soft dependency (`softdepend: [MCAgents, MCMultiverse, MCRealm]` in
`plugin.yml`), so it enables first when present. The tools use the agent contract of the
MCLibs plugin and reach MCAgents through the service it registers there. That needs
**MCAgents 9.0.0 or newer**. Without it nothing else changes: MCIdentity carries on
without the tools.

The tool code lives in the `tools` module
(`io.github.mcoriax.mcidentity.tools`), and the registration in
`bukkit/bridge/mcagents`.
