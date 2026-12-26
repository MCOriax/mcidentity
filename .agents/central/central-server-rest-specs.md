---
name: Central Server REST Specs
description: The REST contract MCIdentity uses to talk to the MCIdentity central server through MCIdentityCentralServer and CentralStorageClient, with transport, authentication, failure handling and endpoints.
tags:
  - agents/domain
  - area/central
related:
  - "[[storage-abstraction]]"
  - "[[safe-degradation]]"
  - "[[secret-management]]"
source-paths:
  - common/src/main/java/io/github/mcoriax/mcidentity/common/central/
  - bukkit/src/main/resources/settings.yml
updated: 2026-12-26
---

# Central Server REST Specs

With `database.type: central`, game servers persist through the MCIdentity central REST server via `MCIdentityCentralServer` in `common/central`.

## Transport

- Requests are asynchronous JSON over the MCLibs `CentralHttpClient`, which fails the
  future of a failed call. `CentralStorageClient` wraps it with the storage rules: `write` and
  `readOrThrow` log a failure and pass it on, `read` answers a fallback, and `close` waits for the requests
  still running, because the last writes are sent while the server stops.
- `central_server.url` must start with `https://`; `http://` is only for this machine.
  Otherwise the plugin disables itself with a message.
- Return `CompletableFuture`; hop back to the `PlatformScheduler` only for world or
  inventory effects.
- Content type is `application/json` for request and response bodies.
- Connect and request timeout: `central_server.timeout_seconds` in `settings.yml`
  (default `10`).

## Authentication

- With an issued key (`mcc_{id}.{seed}`) the MCLibs client signs every request with ML-DSA-65
  and never sends the key. With the master key it sends `Authorization: Bearer <token>`.
- The token comes from `settings.yml` only; see [[secret-management]].

## Failure

- On timeout or transport error, degrade per [[safe-degradation]].
- Cold boot: if the central server is unreachable at login, `PlayerLoginListener`
  refuses the connection.

## Endpoints

All player routes key by the player UUID (since 5.0.0).

| Method and path | Body / answer |
|---|---|
| `GET /health` | `200` when ready. |
| `POST /v1/professions` / `GET /v1/professions` | `{systemCode, displayName}` |
| `POST /v1/players` | `{playerUuid, stats{statPoints, energy, health, food, strength, defense, wisdom, luck, agility, resilience}}`, creates only when absent, any `2xx` |
| `GET` / `PUT /v1/players/:uuid/stats` | the stats object above |
| `GET /v1/players/:uuid/stats/:key` | `{value}` |
| `POST /v1/players/:uuid/stats/:key/add` | `{amount}` |
| `POST /v1/players/:uuid/stats/change` | `{changes{statPoints, strength, ...}}`, amounts, all or nothing; answers all stats; `409 not_enough` when a value would fall below 0 |
| `GET` / `PUT /v1/players/:uuid/profession` | `{professionCode}`; `404` when none is stored |
| `GET` / `PUT /v1/players/:uuid/professions/:code/progress` | `{level, exp}`; `404` when never worn. `PUT` takes an optional `expected{level, exp}` and answers `409 progress_changed` when the row differs or is missing |
| `POST /v1/profession-logs` | `{playerUuid, professionCode, actionType}` |

## Rules and Invariants

- Keep request and response bodies in sync with the server's contract, and document
  any change in `wiki/reference/api.md` and `wiki/reference/database.md`.
