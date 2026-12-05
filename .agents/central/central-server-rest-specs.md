---
name: Central Server REST Specs
description: The REST contract MCIdentity uses to talk to the MCIdentity central server through MCIdentityCentralServer and CentralHttpClient, with transport, authentication, failure handling and endpoints.
tags:
  - agents/domain
  - area/central
related:
  - "[[storage-abstraction]]"
  - "[[safe-degradation]]"
  - "[[secret-management]]"
source-paths:
  - common/src/main/java/io/github/mcoriax/mcidentity/common/central/
  - platforms/spigotmc/src/main/resources/config.yml
updated: 2026-12-04
---

# Central Server REST Specs

With `database.type: central`, game servers persist through the MCIdentity central REST server via `MCIdentityCentralServer` in `common/central`.

## Transport

- Requests are asynchronous JSON over a pooled `HttpClient` in `CentralHttpClient`.
  Return `CompletableFuture`; hop back to the `PlatformScheduler` only for world or
  inventory effects.
- Content type is `application/json` for request and response bodies.
- Connect and request timeout: `central_server.timeout_seconds` in `config.yml`
  (default `10`).

## Authentication

- Every request sends `Authorization: Bearer <central_server.token>`.
- The token comes from `config.yml` only; see [[secret-management]].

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
| `GET` / `PUT /v1/players/:uuid/profession` | `{professionCode}`; `404` when none is stored |
| `GET` / `PUT /v1/players/:uuid/professions/:code/progress` | `{level, exp}`; `404` when never worn |
| `POST /v1/profession-logs` | `{playerUuid, professionCode, actionType}` |

## Rules and Invariants

- Keep request and response bodies in sync with the server's contract, and document
  any change in `wiki/reference/api.md` and `wiki/reference/database.md`.
