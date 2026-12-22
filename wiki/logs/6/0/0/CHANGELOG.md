# Changelog — 6.0.0

**Released:** 2026-12-22

A smaller MCIdentity with the same commands, permissions, settings and stored data. The
code it shared with other MCEngine family plugins now comes from the MCLibs plugin, which
is required. The published libraries changed, so this is a major version.

## Added

- Four library classes for plugins that store data the way MCIdentity does: `DatabaseWorker`
  and `CentralStorageClient` in `mcidentity-common`, `DatabaseOptions` and `StorageRetry`
  in `mcidentity-bukkit`. See [Developer API Usage](../../../../reference/api.md).
- `mcidentity-bukkit` brings `mcidentity-common` with it, and `mcidentity-common` brings
  `mcidentity-api`.

## Changed

- MCIdentity needs the MCLibs plugin. The AI tools and `global` AI settings need MCAgents
  7.0.0 or newer.
- A `central_server.url` that does not start with `http://` or `https://`, and an unknown
  `database.type`, disable the plugin with a message.
- A failed central server request logs one line instead of a stack trace.

## Removed

- The `agents.model` key of old `config.yml` files is no longer read. Use `agents.text`.
- From `mcidentity-bukkit`: the `scheduler` package, `AbstractMCIdentityPlugin`,
  `AgentsSettings` and `SkullTextures`. Use the MCLibs `PlatformScheduler`,
  `AgentsSettings` and `SkullTextures`; the plugin class is now `MCIdentityPlugin`.
- From `mcidentity-common`: `CentralHttpClient` (use `CentralStorageClient`),
  `MCIdentityManager.createDatabase` and its texture, experience and stats listener handles.
- The `exportJar` task and `ENGINE_PLUGIN_JAR_PATH`. Download the jar from the GitHub
  release, or take it from `platforms/engine/build/libs/` after a build.

## Fixed

- `MCIdentityStatAddEvent` is fired before a player spends stat points, and cancelling it
  stops the change. Before, nothing fired it.
- The strength bonus is added before other plugins read the damage of a hit. Before, it was
  added last, so protection plugins and the health of the player hit ignored it.
- The healing timer of a player is dropped when they leave.
- Stopping the server waits up to ten seconds for storage writes that are still queued.
  Before, the last changes of the players online could be lost.

## Upgrading

1. Install MCLibs 0.1.0 or newer.
2. MCIdentitySkill, MCIdentityRune and MCIdentityCosmetic releases built for 5.x use classes
   that are gone. Update them together with MCIdentity to releases built for 6.0.0.
3. If `config.yml` still has `agents.model`, move its value to `agents.text`.
4. Replace the MCIdentity jar and restart. Stored data is unchanged.
