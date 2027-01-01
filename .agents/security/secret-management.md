---
name: Secret Management
description: Where MCIdentity reads its secrets (publishing credentials and the central server token) and the rules for never hardcoding or logging them.
tags:
  - agents/domain
  - area/security
related:
  - "[Publish a Release](../skills/publish-release/SKILL.md)"
  - "[[central-server-rest-specs]]"
source-paths:
  - build.gradle
  - bukkit/src/main/java/io/github/mcoriax/mcidentity/bukkit/DefaultSettings.java
updated: 2026-12-26
---

# Secret Management

Secrets are read only from environment variables or the settings of MCLibs, never from source.

## Sources

| Secret | Where it is read |
|---|---|
| `GITHUB_ACTOR`, `GITHUB_TOKEN` | Environment; used by the build to resolve the MCLibs libraries from GitHub Packages and to publish. |
| `central_server.token` | The settings at runtime, for `database.type: central`. An issued key of the central server, one for each game server, or its master key. See [[central-server-rest-specs]]. |
| `agents.token` | The settings of MCLibs; `global` resolves the key from MCAgents at runtime. |

## Rules and Invariants

- Never hardcode a token in source, tests, fixtures or docs. Shipped defaults
  keep `central_server.token` empty.
- Never log secret values. `MCIdentityLifecycle` logs the agents model on enable,
  never the key.
- Fail with a clear, non-leaking message when a required secret is missing.
