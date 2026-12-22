---
name: 0005 Shared Code from MCLibs
description: MCIdentity takes scheduling, the agent contract, head textures and the HTTP client from the MCLibs server plugin, and publishes only the storage helpers its add-ons share.
tags:
  - agents/decision
date: 2026-12-22
status: accepted
related:
  - "[[repository-rules]]"
  - "[[0002-keep-shared-plugin-code-in-core]]"
---

# 0005 Shared Code from MCLibs

## Context

The core carried its own scheduler, central server client, head texture helper, `agents` settings and a reflective copy of the MCAgents tool interface. Other MCEngine family plugins carry the same code. The add-ons also copied the core's database settings reader, storage start-up and SQL executor.

## Decision

Depend on the MCLibs plugin at runtime (`depend` in `plugin.yml`) and compile against its published `plugin-libs-*` libraries as `compileOnly`. Code only the MCIdentity family needs stays here as small public types: `DatabaseWorker`, `CentralStorageClient`, `DatabaseOptions` and `StorageRetry`. This supersedes [[0002-keep-shared-plugin-code-in-core]].

## Consequences

- The server needs MCLibs 0.1.0 or newer, and MCAgents 7.0.0 or newer for the AI tools.
- Add-ons built on the scheduler or `CentralHttpClient` of 5.x must move to MCLibs and `CentralStorageClient`.
- The four public types are a contract with the add-ons: changing one is a breaking change.
- The libraries resolve from GitHub Packages, so a build needs `GITHUB_ACTOR` and `GITHUB_TOKEN`.

## Evidence

- `build.gradle`, `platforms/engine/src/main/resources/plugin.yml`, [[2026-12-22-optimize-plugin]]
