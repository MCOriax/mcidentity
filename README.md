# MCOriax Identity Plugin

The identity system for Minecraft servers on **SpigotMC**, **PaperMC** and **Folia**.

An identity key is an item that owns nine **Stats** and stat points. The player who wears it has live health, food and energy.
Everything else is an add-on, so a server installs only what it uses:
[professions](https://github.com/MCOriax/mcidentity-professions),
[sigils](https://github.com/MCOriax/mcidentity-sigils), skills, runes and cosmetics.

## Key features

- One universal jar for SpigotMC, PaperMC and Folia.
- Storage: SQLite (default), MySQL, PostgreSQL, MongoDB, or the MCIdentity central server.
- RAM-cached and asynchronous, no blocking work on the game thread.
- An inventory and an ender chest for every identity, kept by MCMultiverse or MCRealm, off until switched on.
- A small shared API for add-ons: `MCIdentityProvider`, `IdentityDisplay`, `MCIdentityStatAddEvent` and `MCIdentityDodgeEvent`.
- Optional read-only AI tools for [MCAgents](wiki/reference/agent-tools.md).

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

The folder [`skills/`](skills) teaches AI agents to work with MCIdentity from another plugin: read and change
stats and health, open the inventory of an identity, listen to events, and show text through MCIdentity.

## License

MCIdentity is open core. You may use, change and sell it under the
[MCOriax Open Core License](LICENSE), which is the MIT License with one added condition: if
you build on it, fork it, distribute it or sell it, say where the original comes from and
link to <https://github.com/MCOriax/mcidentity>.
[Read what this means](https://mcengine.github.io/license/).
