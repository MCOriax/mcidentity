# MCOriax Identity Plugin

A robust, high-performance profession manager for Minecraft servers,
supporting **SpigotMC**, **PaperMC**, and **Folia** — including native
compatibility with Folia's regionalized multi-threading architecture.

Each player has one character with nine **Stats** and wears one **Profession** at
a time, each with its own level and EXP. Skills, runes, and cosmetics ship as
separate add-ons.

## Key features

- Multi-platform: SpigotMC, PaperMC, and Folia from a single shaded server jar.
- One character per player, keyed by the player UUID; wear a profession with
  `/identity wear` or the profession GUI, gated by per profession permissions.
- Selectable storage: SQLite (default), MySQL, PostgreSQL, MongoDB, or the
  MCIdentity central REST server.
- RAM-cached and fully asynchronous — no blocking work on the game thread.
- Professions are settings in the database: write your own, or install
  [MCIdentityProfessionExamples](https://github.com/MCOriax/mcidentity-profession-examples)
  for 21 ready-made ones.
- An inventory and an ender chest for every identity, kept by MCMultiverse or MCRealm. Both are
  off until you switch them on.
- Custom `MCProfessionEquipEvent`, `MCProfessionUnequipEvent` and `MCIdentityStatAddEvent` types and one API class,
  `MCIdentityProvider`. Another plugin can bring professions, effects and EXP actions of its own.
- Optional read-only AI tools for [MCAgents](wiki/reference/agent-tools.md),
  so players can ask about their worn profession and stats.

## Ask the AI

`/identity ask <text>` asks the AI one question, and `/identity chat` starts a conversation. The AI gets only the tools of MCIdentity that you
may use, so an answer costs few tokens. Operators can change settings this way too. It needs MCAgents and MCAgentsChat. See
[Ask the AI](wiki/reference/commands.md#ask-the-ai) and [the settings](wiki/environments/env.md).

## Quick start

```bash
./gradlew build                            # compile every module and run tests
./gradlew :bukkit:shadowJar      # build the universal shaded jar
```

Drop the resulting jar and the [MCLibs](https://github.com/MCEngine/mclibs) jar into
your server's `plugins/` directory and restart. The
default SQLite backend needs no configuration.

## Documentation

Full documentation lives in [`wiki/INDEX.md`](wiki/INDEX.md).

Start here:

- [Project Overview](wiki/information/overview.md) — what the plugin is and what
  it deliberately leaves to the add-ons.
- [Installation & Setup](wiki/environments/installation.md) — getting it running
  and connecting it to the central server.
- [Commands & Permissions](wiki/reference/commands.md) — every `/identity`
  subcommand and its permission node.

The project website is <https://mcoriax.github.io/>.

## Skills

The folder [`skills/`](skills) teaches AI agents to work with MCIdentity. Each skill does one
job and needs nothing but its own folder.

- [Configure a Profession](skills/profession-configure/SKILL.md) shows everything a
  profession can do, with examples to copy.
- The skills `mcidentity-*` are for developers of other plugins: read, register and change a
  profession, award EXP, add an effect, read and change levels, stats and health, open the
  inventory of an identity, and listen to events.

## License

MCIdentity is open core. You may use, change and sell it under the
[MCOriax Open Core License](LICENSE), which is the MIT License with one added condition: if
you build on it, fork it, distribute it or sell it, say where the original comes from and
link to <https://github.com/MCOriax/mcidentity>.
[Read what this means](https://mcengine.github.io/license/).
