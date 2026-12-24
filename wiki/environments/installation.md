# Installation & Setup

[← Back to README](../../README.md)

The plugin runs on **SpigotMC**, **PaperMC**, and **Folia** servers. One jar runs on all of them.

1. Place the plugin JAR and the [MCLibs](https://github.com/MCEngine/plugin-libs) JAR
   (0.1.0 or newer, required) in your server's `plugins/` folder.
2. Start the server once to generate the default configuration.
3. Pick a storage backend in `config.yml` (see [Data Storage](../reference/database.md)).
   The default is **SQLite**, which needs no setup at all:
   ```yaml
   database:
     type: sqlite
   ```
   MySQL, PostgreSQL, and MongoDB are configured in their sections under
   `database`. To share the MCIdentity central server (the `server-axum`
   repository) across a network instead, set `database.type: central` and
   point the plugin at your deployment:
   ```yaml
   database:
     type: central
   central_server:
     url: "https://server.com"
     token: "the value of MCCENTRAL_SERVER_API_KEY on the central server"
     timeout_seconds: 10
   ```
4. Restart the server. The plugin initializes the selected storage on startup
   and logs an error if it is unreachable.

## Death behaviour

A player keeps the profession they wear when they die. MCIdentity never drops,
saves or swaps items: the vanilla inventory and enderchest follow the server's own
rules.

With a shared backend (MySQL, PostgreSQL, MongoDB, or the central server),
every game server on the network uses the same connection settings, so
professions, levels and stats follow players between servers automatically.
