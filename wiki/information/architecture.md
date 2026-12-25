# System Architecture

[← Back to README](../../README.md)

This document describes how the **MCOriax Identity Plugin** is structured: its
Gradle modules, the dependency rules between them, the storage abstraction, and
how the code runs on each server. For how the build itself is
assembled see [Project Structure](project-structure.md). For
configuration see
[Installation & Setup](../environments/installation.md) and [Data Storage](../reference/database.md); for the
public integration surface see [Developer API Usage](../reference/api.md).

**Contents**

1. [Architectural overview](#1-architectural-overview)
2. [Modules](#2-modules)
3. [Dependency rules](#3-dependency-rules)
4. [Storage layer](#4-storage-layer)
5. [Bukkit platform layer](#5-bukkit-platform-layer)
6. [Platform module](#6-platform-module)
7. [Execution model](#7-execution-model)

---

## 1. Architectural overview

The plugin is a **Gradle multi project** build defined in `settings.gradle`
(`rootProject.name = mcidentity`). All packages sit under `io.github.mcoriax.mcidentity`.
The design separates pure Java contracts and data handling from platform
specific code:

```
api        pure Java contracts (interfaces + models, no implementation)
  ▲
common     cross platform data layer (storage backends, managers)
  ▲
bukkit     the plugin (lifecycle, commands, listeners, events), its resources
           and the universal jar
```

Higher modules depend on lower ones, never the reverse. The pure Java modules
(`api`, `common`) never import a platform type.

---

## 2. Modules

### `api` — [`api/`](../../api/)

Pure Java contracts: interfaces and models only, no implementation.

- `api/model` — domain model interfaces and value types (`PlayerStats`,
  `ProfessionProgress`, `ActiveProfessionSession`, `ProfessionDefinition`, `Profession`,
  `ActionType`).
- `api/effect` — `ProfessionEffect`, the contract of an effect another plugin adds.
- `api/db` — the `IMCIdentityDB` persistence contract.

### `common` — [`common/`](../../common/)

The cross platform data layer with selectable storage backends.

- `common` — `MCIdentityProvider`, the whole API, and the package-private classes that do
  its work: `PlayerCharacters` (storage and session in step), `ProfessionEffects`,
  `ProfessionStorage`, `DatabaseFactory`, `SessionCache`, `ProfessionRegistry` and
  `PlayerStateStore`; `OrderedPlayerDB`, which saves the changes of one player in order
  through `PlayerQueue`; `IdentityServer`, what it asks of the server;
  and `BaseProfession` (the hardcoded `player` profession).
- `common/model` — the model implementations every backend returns:
  `PlayerStatsRecord`, `ProfessionProgressRecord`, and `ConfiguredProfession`
  (the code and name of a stored profession).
- `common/central` — `MCIdentityCentralServer`, the `IMCIdentityDB`
  implementation that calls the central REST server over a pooled `HttpClient`.
- `common/db` — `StatKeys` (the shared stat allow list), `AbstractSqlDB`, and
  the `SQLiteDB`, `MySQLDB`, `PostgreSQLDB`, and `MongoDB` backends.
  `AbstractSqlDB` keeps the connections open in a pool and delegates to package-private helpers, one job each:
  `SqlSchema` (retired-table drops, migrations, DDL), `SqlIdentityRows` (inserts and
  row reads), and `StatStatements` (the per-stat statements rendered from the allow
  list). `MongoDB` keeps its document layout and mappings in `MongoDocuments` and its
  start-up drops and indexes in `MongoSchema`.
- `DatabaseWorker` in `common/db` runs a backend's work on its own threads, and
  `CentralStorageClient` in `common/central` sends the central server requests. Both
  are public, because the add-ons use them too.

### `tools` — [`tools/`](../../tools/)

Pure Java definitions of the read-only tools MCAgents can call for a player,
written against the agent contract of the MCLibs plugin. The tools read plain data
through `IdentityToolPort`, which `bukkit/bridge/mcagents` implements. See
[MCAgents Tools](../reference/agent-tools.md).

### `bukkit` — [`bukkit/`](../../bukkit/)

The plugin itself, on every server (see
[Bukkit platform layer](#5-bukkit-platform-layer)), with its resources and the single
universal jar (see [The universal jar](#6-the-universal-jar)).

---

## 3. Dependency rules

- `api` and `common` are pure Java and must never import a Bukkit or platform
  type; they can be unit tested without a server.
- Platform code lives only in `bukkit`.
- Code that other MCEngine plugins need too comes from the
  [MCLibs](https://github.com/MCEngine/plugin-libs) plugin, which must be installed: the
  scheduler, the agent contract, head textures and the HTTP client.
- Every storage backend implements the same `IMCIdentityDB` contract from `api`,
  so gameplay code never knows which storage is active.
- The `api`, `common`, and `bukkit` modules are published to GitHub Packages for
  third party consumers; the server jar is distributed as the plugin.

### One API file

`MCIdentityProvider` is the only entry point into identity data and state. Commands,
listeners, menus, AI tools and other plugins go through it. Other plugins take it from
Bukkit's services manager.

Three rules keep that boundary intact:

1. **The provider only delegates.** Each function calls one class that does the work, and
   those classes are package-private.
2. **The backend is private.** The provider never hands out its `IMCIdentityDB`, so no
   platform class names a concrete backend or the persistence contract.
3. **Both rules are tested.** `ArchitectureBoundaryTest` fails the build when `bukkit`
   names a storage class, or when the provider holds a loop, a stream, a lock or a static
   instance. The fix is to add what the caller needs to the provider, and its logic to the
   class behind it.

---

## 4. Storage layer

Storage is selected with `database.type` in `config.yml` and hidden behind the
`IMCIdentityDB` contract:

- `SQLiteDB`, `MySQLDB`, and `PostgreSQLDB` share their query logic through
  `AbstractSqlDB` and differ only in schema DDL and upsert dialect.
- `MongoDB` stores each identity as a single document with embedded properties,
  stats, and session state.
- `MCIdentityCentralServer` implements the same contract by sending asynchronous
  JSON requests over one pooled HTTP client, carrying the bearer token from
  `central_server.token`.
- Stat identifiers are validated against the `StatKeys` allow list before use.

The SQLite schema matches the central server's, so a database file can be moved
between a game server and a central deployment. See [Data Storage](../reference/database.md)
for the table list and backend configuration.

---

## 5. Bukkit platform layer

The `bukkit` module holds everything that touches the server API:

- `bukkit` — `MCIdentityLifecycle`, which the plugin class starts: the enable and disable order and the
  services every other class uses. `ProfessionConfigLoader` reads the profession files, its own
  and those of an add-on, and `BukkitIdentityServer` does the server work of the provider.
- `bukkit/config` and `bukkit/storage` — `DatabaseOptions` reads the connection settings
  and `StorageRetry` repeats the storage start-up until it succeeds. Add-ons use both.
- `bukkit/commands` (+ `utils`) — the `/identity` command executor and its per
  subcommand helpers; `bukkit/tabcompleter` provides tab completion.
- `bukkit/listeners` (+ `utils`) — the EXP listeners by theme, the lifecycle, stats,
  name tag and respawn listeners, and the cold boot login protection of the central server.
- `bukkit/visual` — `IdentityVisuals`, the action bar, name tag, health and food bars.
- `bukkit/event` — custom `MCIdentity*Event` and `MCProfession*Event` types
  fired for third party plugins.
- `bukkit/profession` — `ProfessionWearing`, the single entry point that wears
  and unwears a profession.
- `bukkit/util` — experience math, the buffered passive base profession EXP
  service and cooldown tracking.

---

## 6. The universal jar

[`bukkit/src/main/resources/`](../../bukkit/src/main/resources/) holds `plugin.yml`,
`config.yml`, and `textures.yml`, and `bukkit` builds the jar. At
start-up the plugin asks MCLibs for the scheduler of the server it runs on, so the same
code runs unchanged on SpigotMC, PaperMC and Folia.

---

## 7. Execution model

- **Asynchronous storage.** Every storage operation runs off the main game
  thread on a dedicated worker pool, so the game thread is never blocked.
- **RAM caching.** Player sessions and profession config are
  cached in memory by `MCIdentityProvider` and synced back to storage.
- **Safe failures.** A failed read or write is logged and changes nothing. A
  failed read never counts as "no data", and earned EXP waits in memory until
  storage accepts it.
- **Shared storage.** Stats change by an amount, and progress is replaced only
  when it is still what the plugin read, so several servers can use one storage.
- **Buffered passive EXP.** Passive base leveling EXP is buffered per player
  in memory and flushed to storage in bulk (every five minutes and on quit).
- **Cold boot protection.** With the `central` backend, pre login pings run on
  the async login thread and retry storage initialization automatically, so a
  cold started central server delays startup instead of breaking it.
